package com.campus.secondhand.controller;

import com.campus.secondhand.service.IdleItemService;
import com.campus.secondhand.service.OrderService;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.util.RedisCacheService;
import com.campus.secondhand.vo.ResultVo;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 平台数据统计接口（由 Spring Security 统一校验 ROLE_ADMIN，高频聚合结果走 Redis 随机 TTL 缓存）
 */
@RestController
@RequestMapping("statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};
    private static final TypeReference<List<Map<String, Object>>> LIST_MAP_TYPE = new TypeReference<>() {};

    private final IdleItemService idleItemService;
    private final OrderService orderService;
    private final UserService userService;
    private final RedisCacheService redisCacheService;

    @GetMapping("/trading-data")
    public ResultVo<?> getTradingData() {
        Map<String, Object> data = redisCacheService.getOrLoad(
                RedisCacheService.KEY_STATS_TRADING,
                MAP_TYPE,
                600,
                900,
                () -> {
                    Map<String, Object> map = new HashMap<>();
                    int totalOrders = orderService.getTotalOrderCount();
                    BigDecimal totalAmount = orderService.getTotalOrderAmount();
                    int currentMonthOrders = orderService.getCurrentMonthOrderCount();
                    BigDecimal currentMonthAmount = orderService.getCurrentMonthOrderAmount();

                    map.put("totalOrders", totalOrders);
                    map.put("totalAmount", totalAmount);
                    map.put("currentMonthOrders", currentMonthOrders);
                    map.put("currentMonthAmount", currentMonthAmount);
                    return map;
                }
        );
        return ResultVo.success(data);
    }

    @GetMapping("/monthly-statistics")
    public ResultVo<?> getMonthlyStatistics() {
        List<Map<String, Object>> monthlyData = redisCacheService.getOrLoad(
                RedisCacheService.KEY_STATS_MONTHLY,
                LIST_MAP_TYPE,
                600,
                900,
                orderService::getMonthlyOrderStatistics
        );
        return ResultVo.success(monthlyData);
    }

    @GetMapping("/category-statistics")
    public ResultVo<?> getCategoryStatistics() {
        List<Map<String, Object>> categoryData = idleItemService.getCategoryStatistics();
        return ResultVo.success(categoryData);
    }

    @GetMapping("/user-statistics")
    public ResultVo<?> getUserStatistics() {
        Map<String, Object> userData = redisCacheService.getOrLoad(
                RedisCacheService.KEY_STATS_USER,
                MAP_TYPE,
                600,
                900,
                () -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("totalUsers", userService.getTotalUserCount());
                    map.put("newUsers", userService.getNewUserCount());
                    map.put("activeUsers", userService.getActiveUserCount());
                    return map;
                }
        );
        return ResultVo.success(userData);
    }
}

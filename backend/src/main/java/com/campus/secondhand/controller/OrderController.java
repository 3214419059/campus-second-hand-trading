package com.campus.secondhand.controller;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.converter.OrderConverter;
import com.campus.secondhand.dto.OrderActionDTO;
import com.campus.secondhand.dto.OrderCreateDTO;
import com.campus.secondhand.dto.OrderUpdateDTO;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.security.LoginUser;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.IdleItemService;
import com.campus.secondhand.service.OrderService;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 校内订单闭环接口：
 * 下单(0待接单) -> 卖家接单锁定商品(1, idle=4) / 卖家拒绝(5) -> 校内当面交接(2) / 取消解锁(4) -> 确认收货自动标记售出(3, idle=5)
 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final IdleItemService idleItemService;

    @PostMapping("/add")
    public ResultVo<?> addOrder(@Valid @RequestBody OrderCreateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        userService.assertCampusVerified(userId);

        IdleItem target = idleItemService.getIdleItem(dto.getIdleId());
        if (target == null || target.getIdleStatus() == null || target.getIdleStatus() != 1) {
            return ResultVo.fail(ErrorMsg.PARAM_ERROR, "商品已锁定、售出或下架");
        }
        if (target.getUserId().equals(userId)) {
            return ResultVo.fail(ErrorMsg.PARAM_ERROR, "不能购买自己发布的商品");
        }

        Order order = OrderConverter.toEntity(dto, userId);
        if (orderService.addOrder(order)) {
            return ResultVo.success(orderService.getOrder(order.getId()));
        }
        return ResultVo.fail(ErrorMsg.SYSTEM_ERROR);
    }

    @GetMapping("/info")
    public ResultVo<?> getOrderInfo(@RequestParam("id") Long id) {
        Order order = orderService.getOrder(id);
        if (order == null) {
            return ResultVo.fail(ErrorMsg.PARAM_ERROR, "订单不存在");
        }
        LoginUser loginUser = SecurityUtils.getCurrentLoginUser();
        if (loginUser == null) {
            return ResultVo.fail(ErrorMsg.TOKEN_INVALID);
        }
        boolean isOwnerOrSeller = order.getUserId().equals(loginUser.getId())
                || (order.getIdleItem() != null && loginUser.getId().equals(order.getIdleItem().getUserId()));
        if (loginUser.isAdmin() || isOwnerOrSeller) {
            return ResultVo.success(order);
        }
        return ResultVo.fail(ErrorMsg.FORBIDDEN);
    }

    /**
     * 卖家接单并锁定商品（0 -> 1，商品自动置为 4=交易锁定）
     */
    @PostMapping("/accept")
    public ResultVo<?> acceptOrder(@Valid @RequestBody OrderActionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(orderService.acceptOrder(dto.getId(), userId));
    }

    /**
     * 卖家拒绝订单（0 -> 5）
     */
    @PostMapping("/reject")
    public ResultVo<?> rejectOrder(@Valid @RequestBody OrderActionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(orderService.rejectOrder(dto.getId(), userId, dto.getReason()));
    }

    /**
     * 买家/卖家取消订单（若已锁定商品则自动解锁恢复在售）
     */
    @PostMapping("/cancel")
    public ResultVo<?> cancelOrder(@Valid @RequestBody OrderActionDTO dto) {
        LoginUser loginUser = SecurityUtils.getCurrentLoginUser();
        if (loginUser == null) {
            return ResultVo.fail(ErrorMsg.TOKEN_INVALID);
        }
        return ResultVo.success(orderService.cancelOrder(dto.getId(), loginUser.getId(), loginUser.isAdmin(), dto.getReason()));
    }

    /**
     * 买家在线模拟支付
     */
    @PostMapping("/pay")
    public ResultVo<?> payOrder(@Valid @RequestBody OrderActionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(orderService.payOrder(dto.getId(), userId, dto.getPaymentWay()));
    }

    /**
     * 卖家确认校内当面交接（1 -> 2）
     */
    @PostMapping("/deliver")
    public ResultVo<?> deliverOrder(@Valid @RequestBody OrderActionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(orderService.deliverOrder(dto.getId(), userId));
    }

    /**
     * 买家确认收货（自动标记商品已售出并下架 idle_status=5）
     */
    @PostMapping("/confirm")
    public ResultVo<?> confirmReceipt(@Valid @RequestBody OrderActionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(orderService.confirmReceipt(dto.getId(), userId));
    }

    /**
     * 修改约定自提时间与交接备注
     */
    @PostMapping("/meetup")
    public ResultVo<?> updateMeetup(@Valid @RequestBody OrderActionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(orderService.updateMeetupInfo(dto.getId(), userId, dto.getMeetupTime(), dto.getOrderRemark()));
    }

    /**
     * 兼容旧订单更新端点（内部收口至带权限校验的状态机）
     */
    @PostMapping("/update")
    public ResultVo<?> updateOrder(@Valid @RequestBody OrderUpdateDTO dto) {
        Order order = OrderConverter.toEntity(dto);
        if (orderService.updateOrder(order)) {
            return ResultVo.success(orderService.getOrder(dto.getId()));
        }
        return ResultVo.fail(ErrorMsg.ORDER_STATUS_ERROR);
    }

    @GetMapping("/my")
    public ResultVo<?> getMyOrder() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(orderService.getMyOrder(userId));
    }

    @GetMapping("/my-sold")
    public ResultVo<?> getMySoldIdle() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(orderService.getMySoldIdle(userId));
    }
}

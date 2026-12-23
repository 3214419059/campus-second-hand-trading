package com.campus.secondhand.controller;

import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.NotificationService;
import com.campus.secondhand.vo.ResultVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 全站消息推送提醒接口（新咨询 / 新订单 / 新评价 / 系统通知）
 */
@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/list")
    public ResultVo<?> listNotifications(@RequestParam(value = "type", required = false) String type,
                                         @RequestParam(value = "limit", defaultValue = "50") int limit) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(notificationService.getMyNotifications(userId, type, limit));
    }

    @GetMapping("/unread-summary")
    public ResultVo<?> getUnreadSummary() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(notificationService.getUnreadSummary(userId));
    }

    @PostMapping("/read/{id}")
    public ResultVo<?> markRead(@PathVariable("id") Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        notificationService.markRead(userId, id);
        return ResultVo.success();
    }

    @PostMapping("/read-all")
    public ResultVo<?> markAllRead(@RequestParam(value = "type", required = false) String type) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(notificationService.markAllRead(userId, type));
    }
}

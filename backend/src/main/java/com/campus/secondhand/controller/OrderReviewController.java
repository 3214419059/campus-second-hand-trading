package com.campus.secondhand.controller;

import com.campus.secondhand.dto.OrderReviewCreateDTO;
import com.campus.secondhand.security.SecurityUtils;
import com.campus.secondhand.service.OrderReviewService;
import com.campus.secondhand.vo.ResultVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单双向评价与信用分联动接口
 */
@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
public class OrderReviewController {

    private final OrderReviewService orderReviewService;

    @PostMapping("/add")
    public ResultVo<?> submitReview(@Valid @RequestBody OrderReviewCreateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResultVo.success(orderReviewService.submitReview(userId, dto));
    }

    @GetMapping("/order")
    public ResultVo<?> getOrderReviews(@RequestParam("orderId") Long orderId) {
        return ResultVo.success(orderReviewService.getOrderReviews(orderId));
    }

    @GetMapping("/user")
    public ResultVo<?> getUserReviews(@RequestParam("userId") Long userId) {
        return ResultVo.success(orderReviewService.getUserReviews(userId));
    }
}

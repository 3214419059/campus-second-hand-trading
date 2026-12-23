package com.campus.secondhand.service;

import com.campus.secondhand.dto.OrderReviewCreateDTO;
import com.campus.secondhand.entity.OrderReview;

import java.util.List;

/**
 * 订单双向评价与信用分联动服务
 */
public interface OrderReviewService {

    OrderReview submitReview(Long reviewerId, OrderReviewCreateDTO dto);

    List<OrderReview> getOrderReviews(Long orderId);

    List<OrderReview> getUserReviews(Long userId);
}

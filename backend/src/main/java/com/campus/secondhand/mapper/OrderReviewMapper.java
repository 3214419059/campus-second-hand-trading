package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.OrderReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderReviewMapper {

    int insert(OrderReview record);

    OrderReview selectByOrderAndReviewer(@Param("orderId") Long orderId, @Param("reviewerId") Long reviewerId);

    List<OrderReview> selectByOrderId(@Param("orderId") Long orderId);

    List<OrderReview> selectByRevieweeId(@Param("revieweeId") Long revieweeId);
}

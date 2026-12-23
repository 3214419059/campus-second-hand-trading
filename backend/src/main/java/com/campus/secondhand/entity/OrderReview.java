package com.campus.secondhand.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 订单双向评价实体 sh_order_review
 */
@Data
public class OrderReview implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long orderId;

    private Long idleId;

    private Long reviewerId;

    private Long revieweeId;

    /**
     * 评价人角色（BUYER / SELLER）
     */
    private String reviewerRole;

    /**
     * 评分（1 ~ 5 星）
     */
    private Byte rating;

    private String content;

    /**
     * 本次评价带来的信用分变动
     */
    private Integer creditDelta;

    private Date createTime;

    private User reviewer;

    private User reviewee;

    private IdleItem idleItem;
}

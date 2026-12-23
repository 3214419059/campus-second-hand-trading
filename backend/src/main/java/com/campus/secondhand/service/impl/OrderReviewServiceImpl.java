package com.campus.secondhand.service.impl;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.dto.OrderReviewCreateDTO;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Notification;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.entity.OrderReview;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.mapper.IdleItemMapper;
import com.campus.secondhand.mapper.OrderMapper;
import com.campus.secondhand.mapper.OrderReviewMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.service.NotificationService;
import com.campus.secondhand.service.OrderReviewService;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.util.RedisCacheService;
import com.campus.secondhand.util.SensitiveWordFilter;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class OrderReviewServiceImpl implements OrderReviewService {

    @Resource
    private OrderReviewMapper orderReviewMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private IdleItemMapper idleItemMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserService userService;

    @Resource
    private SensitiveWordFilter sensitiveWordFilter;

    @Resource
    private NotificationService notificationService;

    @Resource
    private RedisCacheService redisCacheService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderReview submitReview(Long reviewerId, OrderReviewCreateDTO dto) {
        Order order = orderMapper.selectByPrimaryKey(dto.getOrderId());
        if (order == null || order.getOrderStatus() == null || order.getOrderStatus() != 3) {
            throw new BusinessException(ErrorMsg.REVIEW_NOT_ALLOWED, "仅已完成订单可进行双向评价");
        }
        IdleItem item = idleItemMapper.selectByPrimaryKey(order.getIdleId());
        if (item == null) {
            throw new BusinessException(ErrorMsg.REVIEW_NOT_ALLOWED, "关联商品不存在");
        }

        String reviewerRole;
        Long revieweeId;
        if (order.getUserId().equals(reviewerId)) {
            reviewerRole = "BUYER";
            revieweeId = item.getUserId();
        } else if (item.getUserId().equals(reviewerId)) {
            reviewerRole = "SELLER";
            revieweeId = order.getUserId();
        } else {
            throw new BusinessException(ErrorMsg.FORBIDDEN, "您不是该订单的交易双方，无权评价");
        }

        if (orderReviewMapper.selectByOrderAndReviewer(order.getId(), reviewerId) != null) {
            throw new BusinessException(ErrorMsg.REVIEW_NOT_ALLOWED, "您已评价过该订单，请勿重复提交");
        }

        String content = dto.getContent() != null ? dto.getContent().trim() : "";
        List<String> badWords = sensitiveWordFilter.findSensitiveWords(content);
        if (!badWords.isEmpty()) {
            throw new BusinessException(ErrorMsg.SENSITIVE_WORD_HIT,
                    "评价内容包含违规词：" + String.join("、", badWords));
        }

        int creditDelta = calculateCreditDelta(dto.getRating());

        OrderReview review = new OrderReview();
        review.setOrderId(order.getId());
        review.setIdleId(order.getIdleId());
        review.setReviewerId(reviewerId);
        review.setRevieweeId(revieweeId);
        review.setReviewerRole(reviewerRole);
        review.setRating(dto.getRating());
        review.setContent(content.isEmpty() ? defaultContent(dto.getRating()) : content);
        review.setCreditDelta(creditDelta);
        review.setCreateTime(new Date());

        orderReviewMapper.insert(review);
        userService.adjustCreditScore(revieweeId, creditDelta);
        redisCacheService.evictUserProfile(revieweeId);

        String roleLabel = "BUYER".equals(reviewerRole) ? "买家" : "卖家";
        String deltaText = creditDelta >= 0 ? ("+" + creditDelta) : String.valueOf(creditDelta);
        notificationService.notify(
                revieweeId,
                Notification.TYPE_REVIEW,
                String.format("收到%s新评价（%d星，信用分%s）", roleLabel, dto.getRating(), deltaText),
                String.format("《%s》评价内容：%s", item.getIdleName(), review.getContent()),
                order.getId(),
                "/order?id=" + order.getId()
        );
        return review;
    }

    @Override
    public List<OrderReview> getOrderReviews(Long orderId) {
        List<OrderReview> list = orderReviewMapper.selectByOrderId(orderId);
        attachUsers(list);
        return list;
    }

    @Override
    public List<OrderReview> getUserReviews(Long userId) {
        List<OrderReview> list = orderReviewMapper.selectByRevieweeId(userId);
        attachUsers(list);
        return list;
    }

    public static int calculateCreditDelta(byte rating) {
        return switch (rating) {
            case 5 -> 2;
            case 4 -> 1;
            case 3 -> 0;
            case 2 -> -3;
            default -> -5;
        };
    }

    private String defaultContent(byte rating) {
        return rating >= 4 ? "交易顺利，校内自提很愉快！" : "交易已完成";
    }

    private void attachUsers(List<OrderReview> list) {
        if (list == null || list.isEmpty()) return;
        Set<Long> uids = new HashSet<>();
        for (OrderReview r : list) {
            if (r.getReviewerId() != null) uids.add(r.getReviewerId());
            if (r.getRevieweeId() != null) uids.add(r.getRevieweeId());
        }
        Map<Long, User> map = new HashMap<>();
        if (!uids.isEmpty()) {
            for (User u : userMapper.findUserByList(new ArrayList<>(uids))) {
                map.put(u.getId(), u);
            }
        }
        for (OrderReview r : list) {
            r.setReviewer(map.get(r.getReviewerId()));
            r.setReviewee(map.get(r.getRevieweeId()));
        }
    }
}

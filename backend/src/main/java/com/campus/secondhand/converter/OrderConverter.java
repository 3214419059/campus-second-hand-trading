package com.campus.secondhand.converter;

import com.campus.secondhand.dto.OrderCreateDTO;
import com.campus.secondhand.dto.OrderUpdateDTO;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.util.IdFactoryUtil;

import java.util.Date;

/**
 * 订单 DTO 与实体转换器
 */
public final class OrderConverter {

    private OrderConverter() {
    }

    public static Order toEntity(OrderCreateDTO dto, Long userId) {
        Order order = new Order();
        order.setIdleId(dto.getIdleId());
        order.setOrderPrice(dto.getOrderPrice());
        order.setOrderNumber(IdFactoryUtil.getOrderId());
        order.setCreateTime(new Date());
        order.setUserId(userId);
        order.setOrderStatus(Order.STATUS_PENDING_ACCEPT);
        order.setPaymentStatus((byte) 0);
        byte tradeType = (dto.getTradeType() != null && dto.getTradeType() == Order.TRADE_TYPE_ONLINE_PAY)
                ? Order.TRADE_TYPE_ONLINE_PAY
                : Order.TRADE_TYPE_FACE_TO_FACE;
        order.setTradeType(tradeType);
        order.setMeetupTime(dto.getMeetupTime() != null ? dto.getMeetupTime().trim() : null);
        order.setOrderRemark(dto.getOrderRemark() != null ? dto.getOrderRemark().trim() : null);
        return order;
    }

    public static Order toEntity(OrderUpdateDTO dto) {
        Order order = new Order();
        order.setId(dto.getId());
        order.setOrderStatus(dto.getOrderStatus());
        order.setPaymentStatus(dto.getPaymentStatus());
        order.setPaymentWay(dto.getPaymentWay());
        order.setTradeType(dto.getTradeType());
        order.setMeetupTime(dto.getMeetupTime());
        order.setOrderRemark(dto.getOrderRemark());
        order.setCancelReason(dto.getCancelReason());
        if (dto.getPaymentStatus() != null && dto.getPaymentStatus().equals((byte) 1)) {
            order.setPaymentTime(new Date());
        }
        return order;
    }
}

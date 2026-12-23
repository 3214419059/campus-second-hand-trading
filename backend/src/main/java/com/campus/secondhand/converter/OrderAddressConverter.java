package com.campus.secondhand.converter;

import com.campus.secondhand.dto.OrderAddressCreateDTO;
import com.campus.secondhand.dto.OrderAddressUpdateDTO;
import com.campus.secondhand.entity.OrderAddress;

/**
 * 订单地址 DTO 与实体转换器
 */
public final class OrderAddressConverter {

    private OrderAddressConverter() {
    }

    public static OrderAddress toEntity(OrderAddressCreateDTO dto) {
        OrderAddress orderAddress = new OrderAddress();
        orderAddress.setOrderId(dto.getOrderId());
        orderAddress.setConsigneeName(dto.getConsigneeName());
        orderAddress.setConsigneePhone(dto.getConsigneePhone());
        orderAddress.setDetailAddress(dto.getDetailAddress());
        return orderAddress;
    }

    public static OrderAddress toEntity(OrderAddressUpdateDTO dto) {
        OrderAddress orderAddress = new OrderAddress();
        orderAddress.setId(dto.getId());
        orderAddress.setOrderId(dto.getOrderId());
        orderAddress.setConsigneeName(dto.getConsigneeName());
        orderAddress.setConsigneePhone(dto.getConsigneePhone());
        orderAddress.setDetailAddress(dto.getDetailAddress());
        return orderAddress;
    }
}

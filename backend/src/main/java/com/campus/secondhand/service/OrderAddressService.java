package com.campus.secondhand.service;

import com.campus.secondhand.entity.OrderAddress;

public interface OrderAddressService {

    /**
     * 为订单添加地址信息
     * @param orderAddressModel
     * @return
     */
    boolean addOrderAddress(OrderAddress orderAddressModel);

    /**
     * 更新订单的地址信息
     * @param orderAddressModel
     * @return
     */
    boolean updateOrderAddress(OrderAddress orderAddressModel);

    /**
     * 获取订单的地址信息
     * @param orderId
     * @return
     */
    OrderAddress getOrderAddress(Long orderId);
}

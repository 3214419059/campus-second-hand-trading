package com.campus.secondhand.service.impl;

import com.campus.secondhand.mapper.OrderAddressMapper;
import com.campus.secondhand.entity.OrderAddress;
import com.campus.secondhand.service.OrderAddressService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

@Service
public class OrderAddressServiceImpl implements OrderAddressService {

    @Resource
    private OrderAddressMapper orderAddressMapper;

    /**
     * 为订单新增地址信息
     * @param orderAddressModel
     * @return
     */
    public boolean addOrderAddress(OrderAddress orderAddressModel){
        return orderAddressMapper.insert(orderAddressModel)==1;
    }

    /**
     * 更新订单的地址信息，未验证用户身份
     * @param orderAddressModel
     * @return
     */
    public boolean updateOrderAddress(OrderAddress orderAddressModel){
        orderAddressModel.setOrderId(null);
        return orderAddressMapper.updateByPrimaryKeySelective(orderAddressModel)==1;
    }

    /**
     * 获取订单的地址信息
     * orderId建索引
     * @param orderId
     * @return
     */
    public OrderAddress getOrderAddress(Long orderId){
        return orderAddressMapper.selectByOrderId(orderId);
    }
}

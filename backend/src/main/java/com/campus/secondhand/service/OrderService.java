package com.campus.secondhand.service;

import com.campus.secondhand.entity.Order;
import com.campus.secondhand.vo.PageVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface OrderService {

    boolean addOrder(Order orderModel);

    Order getOrder(Long id);

    PageVo<Order> findOrderByNumber(String searchValue, int page, int nums);

    boolean updateOrder(Order orderModel);

    /**
     * 卖家接单并锁定商品（0 -> 1，商品状态 1 -> 4）
     */
    Order acceptOrder(Long orderId, Long sellerId);

    /**
     * 卖家拒绝订单（0 -> 5）
     */
    Order rejectOrder(Long orderId, Long sellerId, String reason);

    /**
     * 买家/卖家取消订单（0/1 -> 4，若商品已被该单锁定则自动解锁恢复在售）
     */
    Order cancelOrder(Long orderId, Long operatorId, boolean isAdmin, String reason);

    /**
     * 买家在线模拟支付
     */
    Order payOrder(Long orderId, Long buyerId, String paymentWay);

    /**
     * 卖家确认校内当面交接（1 -> 2）
     */
    Order deliverOrder(Long orderId, Long sellerId);

    /**
     * 买家确认收货（1/2 -> 3，自动标记商品已售出并下架 idle_status=5）
     */
    Order confirmReceipt(Long orderId, Long buyerId);

    /**
     * 更新约定自提时间与备注
     */
    Order updateMeetupInfo(Long orderId, Long operatorId, String meetupTime, String orderRemark);

    List<Order> getMyOrder(Long userId);

    List<Order> getMySoldIdle(Long userId);

    PageVo<Order> getAllOrder(int page, int nums);

    boolean deleteOrder(long id);

    int getTotalOrderCount();

    BigDecimal getTotalOrderAmount();

    int getCurrentMonthOrderCount();

    BigDecimal getCurrentMonthOrderAmount();

    List<Map<String, Object>> getMonthlyOrderStatistics();
}

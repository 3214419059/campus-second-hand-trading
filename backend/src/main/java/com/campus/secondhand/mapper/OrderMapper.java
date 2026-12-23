package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Mapper
public interface OrderMapper {
    int deleteByPrimaryKey(Long id);

    int insert(Order record);

    int insertSelective(Order record);

    Order selectByPrimaryKey(Long id);

    List<Order> getMyOrder(Long userId);

    List<Order> getAllOrder(@Param("begin") int begin, @Param("nums") int nums);

    List<Order> getOrderByNumber(@Param("searchValue") String searchValue,
                                 @Param("begin") int begin,
                                 @Param("nums") int nums);

    int countAllOrder();

    List<Order> findOrderByIdleIdList(@Param("idleIdList") List<Long> idleIdList);

    int countPendingByUserAndIdle(@Param("userId") Long userId, @Param("idleId") Long idleId);

    List<Order> findPendingOrdersByIdleId(@Param("idleId") Long idleId);

    int countCompletedByBuyer(@Param("userId") Long userId);

    int countCompletedBySeller(@Param("sellerId") Long sellerId);

    List<Order> findCompletedSoldOrdersBySeller(@Param("sellerId") Long sellerId, @Param("limit") int limit);

    int updateByPrimaryKeySelective(Order record);

    int updateByPrimaryKey(Order record);

    BigDecimal getTotalOrderAmount();

    int getOrderCountByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    BigDecimal getOrderAmountByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
}

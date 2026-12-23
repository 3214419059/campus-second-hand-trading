package com.campus.secondhand.vo;

import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.entity.OrderReview;
import com.campus.secondhand.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 校园用户公开个人主页 VO（头像、认证徽章、信用分、历史成交统计、好评率、在售商品、历史成交商品、历史评价）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileVo {

    private User user;

    private String creditLevel;

    private Integer goodRate;

    /**
     * 历史售出完成订单数
     */
    private Integer soldCount;

    /**
     * 历史购入完成订单数
     */
    private Integer boughtCount;

    /**
     * 历史总成交笔数（售出 + 购入）
     */
    private Integer totalDealCount;

    private List<IdleItem> onlineItems;

    /**
     * 历史成交记录（已售出完成订单及商品详情）
     */
    private List<Order> soldOrders;

    private List<OrderReview> reviews;
}

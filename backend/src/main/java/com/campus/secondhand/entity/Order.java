package com.campus.secondhand.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 校园交易订单实体 sh_order
 * 订单状态：0待卖家接单、1已接单待面交(已锁定商品)、2已交接待收货、3已完成(商品已售出)、4已取消、5卖家已拒绝
 */
@Data
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final byte STATUS_PENDING_ACCEPT = 0;
    public static final byte STATUS_ACCEPTED_MEETUP = 1;
    public static final byte STATUS_DELIVERED = 2;
    public static final byte STATUS_COMPLETED = 3;
    public static final byte STATUS_CANCELED = 4;
    public static final byte STATUS_REJECTED = 5;

    public static final byte TRADE_TYPE_FACE_TO_FACE = 1;
    public static final byte TRADE_TYPE_ONLINE_PAY = 2;

    private Long id;

    private String orderNumber;

    private Long userId;

    private User user;

    private Long idleId;

    private IdleItem idleItem;

    private BigDecimal orderPrice;

    private Byte paymentStatus;

    private String paymentWay;

    /**
     * 交易方式（1校内当面交易、2在线模拟支付）
     */
    private Byte tradeType;

    /**
     * 约定校内自提时间
     */
    private String meetupTime;

    /**
     * 买家下单备注 / 议价说明
     */
    private String orderRemark;

    /**
     * 取消或卖家拒绝原因
     */
    private String cancelReason;

    private Date createTime;

    private Date paymentTime;

    private Date acceptTime;

    private Date deliverTime;

    private Date finishTime;

    private Byte orderStatus;

    private Byte isDeleted;
}

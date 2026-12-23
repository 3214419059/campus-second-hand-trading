package com.campus.secondhand.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户举报 / 交易纠纷反馈实体 sh_report
 */
@Data
public class Report implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String SCENE_IDLE_VIOLATION = "IDLE_VIOLATION";
    public static final String SCENE_ORDER_DISPUTE = "ORDER_DISPUTE";

    private Long id;

    private Long reporterId;

    private Long idleId;

    /**
     * 关联订单 ID（交易纠纷举报场景必填）
     */
    private Long orderId;

    private Long targetUserId;

    /**
     * 举报场景：IDLE_VIOLATION 违规商品反馈、ORDER_DISPUTE 交易纠纷举报
     */
    private String reportScene;

    private String reasonType;

    private String reasonDetail;

    private String evidenceUrls;

    /**
     * 处理状态（0待处理、1举报成立并处理、2已驳回）
     */
    private Byte status;

    private String handleRemark;

    private Long handlerId;

    private Date createTime;

    private Date handleTime;

    private User reporter;

    private User targetUser;

    private IdleItem idleItem;

    private Order order;
}

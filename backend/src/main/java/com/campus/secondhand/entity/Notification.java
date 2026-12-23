package com.campus.secondhand.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 全站消息推送提醒实体 sh_notification（新咨询 / 新订单 / 新评价 / 系统通知）
 */
@Data
public class Notification implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String TYPE_CONSULT = "CONSULT";
    public static final String TYPE_ORDER = "ORDER";
    public static final String TYPE_REVIEW = "REVIEW";
    public static final String TYPE_SYSTEM = "SYSTEM";

    private Long id;

    private Long userId;

    private String type;

    private String title;

    private String content;

    private Long relatedId;

    private String relatedUrl;

    private Byte isRead;

    private Date createTime;
}

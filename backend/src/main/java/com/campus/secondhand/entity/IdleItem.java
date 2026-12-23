package com.campus.secondhand.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 二手商品实体 sh_idle_item（含成色与草稿箱状态）
 */
@Data
public class IdleItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String idleName;

    private String idleDetails;

    private String pictureList;

    private BigDecimal idlePrice;

    private String idlePlace;

    private Integer idleLabel;

    /**
     * 商品成色（全新/99新/95新/9成新/8成新及以下）
     */
    private String itemCondition;

    private Date releaseTime;

    /**
     * 状态（1在售、2下架、0删除、3草稿箱、4交易锁定、5已售出）
     */
    private Byte idleStatus;

    private Long userId;

    private User user;
}

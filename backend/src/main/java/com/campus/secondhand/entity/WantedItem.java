package com.campus.secondhand.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 校内求购信息实体 sh_wanted_item
 * 状态：1求购中、2已求到、0已删除
 */
@Data
public class WantedItem implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final byte STATUS_DELETED = 0;
    public static final byte STATUS_OPEN = 1;
    public static final byte STATUS_FULFILLED = 2;

    private Long id;

    private Long userId;

    private String title;

    private String description;

    private Integer categoryLabel;

    private BigDecimal maxPrice;

    private String itemCondition;

    private String tradePlace;

    private Byte status;

    private Date createTime;

    private Date updateTime;

    private User user;
}

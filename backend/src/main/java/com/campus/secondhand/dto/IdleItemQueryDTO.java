package com.campus.secondhand.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 闲置商品多维筛选与排序查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IdleItemQueryDTO extends PageQueryDTO {

    private String findValue;

    private Integer idleLabel;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private String itemCondition;

    /**
     * 发布时间筛选（近 N 天，如 3、7、30）
     */
    private Integer days;

    /**
     * 排序方式：latest（默认最新）、price_asc（价格升序）、price_desc（价格降序）
     */
    private String sortBy;

    /**
     * 需要排除的发布者用户 ID（普通用户浏览集市列表时自动排除自己发布的商品）
     */
    private Long excludeUserId;
}

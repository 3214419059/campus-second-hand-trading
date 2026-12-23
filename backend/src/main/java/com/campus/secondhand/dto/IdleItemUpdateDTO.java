package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 更新闲置商品（含编辑、草稿发布、上下架、删除）请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IdleItemUpdateDTO {

    @NotNull(message = "商品ID不能为空")
    private Long id;

    private String idleName;

    private String idleDetails;

    private String pictureList;

    @DecimalMin(value = "0.00", message = "商品价格不能小于0")
    private BigDecimal idlePrice;

    private String idlePlace;

    private Integer idleLabel;

    private String itemCondition;

    private Byte idleStatus;
}

package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 发布闲置商品 / 保存草稿请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IdleItemCreateDTO {

    @NotBlank(message = "商品标题不能为空")
    private String idleName;

    @NotBlank(message = "商品详情不能为空")
    private String idleDetails;

    @NotNull(message = "商品图集不能为空")
    private String pictureList;

    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.00", message = "商品价格不能小于0")
    private BigDecimal idlePrice;

    @NotBlank(message = "校内自提位置不能为空")
    private String idlePlace;

    @NotNull(message = "分类标签不能为空")
    private Integer idleLabel;

    /**
     * 商品成色（全新/99新/95新/9成新/8成新及以下）
     */
    private String itemCondition = "9成新";

    /**
     * 目标状态：1 立即发布（默认），3 保存为草稿
     */
    private Byte idleStatus = 1;
}

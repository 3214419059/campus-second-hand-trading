package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 更新求购信息或状态 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WantedItemUpdateDTO {

    @NotNull(message = "求购ID不能为空")
    private Long id;

    private String title;

    private String description;

    private Integer categoryLabel;

    @DecimalMin(value = "0.00", message = "预算不能小于0")
    private BigDecimal maxPrice;

    private String itemCondition;

    private String tradePlace;

    /**
     * 1求购中、2已求到、0已删除
     */
    private Byte status;
}

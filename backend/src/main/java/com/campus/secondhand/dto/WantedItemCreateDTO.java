package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 发布校内求购信息 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WantedItemCreateDTO {

    @NotBlank(message = "求购标题不能为空")
    private String title;

    @NotBlank(message = "求购详情描述不能为空")
    private String description;

    @NotNull(message = "请选择求购分类")
    private Integer categoryLabel;

    @NotNull(message = "请填写期望最高预算")
    @DecimalMin(value = "0.00", message = "预算不能小于0")
    private BigDecimal maxPrice;

    private String itemCondition = "9成新";

    @NotBlank(message = "请填写期望校内自提地点")
    private String tradePlace;
}

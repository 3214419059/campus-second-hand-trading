package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 新增订单收货地址请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderAddressCreateDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotBlank(message = "收货人姓名不能为空")
    private String consigneeName;

    @NotBlank(message = "收货人手机号不能为空")
    private String consigneePhone;

    @NotBlank(message = "详细地址不能为空")
    private String detailAddress;
}

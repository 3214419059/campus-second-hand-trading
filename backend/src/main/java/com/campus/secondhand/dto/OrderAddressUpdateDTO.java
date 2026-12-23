package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新订单收货地址请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderAddressUpdateDTO {

    @NotNull(message = "订单地址ID不能为空")
    private Long id;

    private Long orderId;

    private String consigneeName;

    private String consigneePhone;

    private String detailAddress;
}

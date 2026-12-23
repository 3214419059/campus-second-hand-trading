package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新收货地址请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressUpdateDTO {

    @NotNull(message = "地址ID不能为空")
    private Long id;

    private String consigneeName;

    private String consigneePhone;

    private String provinceName;

    private String cityName;

    private String regionName;

    private String detailAddress;

    private Boolean defaultFlag;
}

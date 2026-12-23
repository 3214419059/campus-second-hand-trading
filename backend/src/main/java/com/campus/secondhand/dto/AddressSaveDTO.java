package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 新增收货地址请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressSaveDTO {

    @NotBlank(message = "收货人姓名不能为空")
    private String consigneeName;

    @NotBlank(message = "收货人手机号不能为空")
    private String consigneePhone;

    @NotBlank(message = "区域信息不能为空")
    private String provinceName;

    @NotBlank(message = "楼宇信息不能为空")
    private String cityName;

    @NotBlank(message = "楼层信息不能为空")
    private String regionName;

    @NotBlank(message = "详细地址不能为空")
    private String detailAddress;

    private Boolean defaultFlag = Boolean.FALSE;
}

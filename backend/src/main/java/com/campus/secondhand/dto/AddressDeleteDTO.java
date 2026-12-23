package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 删除收货地址请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressDeleteDTO {

    @NotNull(message = "地址ID不能为空")
    private Long id;
}

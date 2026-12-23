package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 发送校园邮箱验证码 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SendVerifyCodeDTO {

    @NotBlank(message = "校园邮箱不能为空")
    private String campusEmail;

    /**
     * 场景：register / login
     */
    private String scene = "login";
}

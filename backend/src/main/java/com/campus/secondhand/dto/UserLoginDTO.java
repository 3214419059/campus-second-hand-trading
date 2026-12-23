package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 普通用户登录请求 DTO（支持密码登录与校园邮箱验证码登录）
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserLoginDTO {

    /**
     * 登录方式：PASSWORD（默认）或 CODE（校园邮箱验证码）
     */
    private String loginType = "PASSWORD";

    /**
     * 登录标识：手机号 / 学号 / 校园邮箱
     */
    @NotBlank(message = "账号不能为空")
    private String accountNumber;

    /**
     * 密码（PASSWORD 模式必填）
     */
    private String userPassword;

    /**
     * 验证码（CODE 模式必填）
     */
    private String verifyCode;
}

package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 校园用户注册请求 DTO（手机号 + 学号/工号 + 校园邮箱 + 验证码）
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserRegisterDTO {

    @NotBlank(message = "手机号不能为空")
    @Size(min = 11, max = 11, message = "手机号长度必须为11位")
    private String accountNumber;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需在6到32位之间")
    private String userPassword;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 32, message = "昵称长度不能超过32位")
    private String nickname;

    @NotBlank(message = "学号/工号不能为空")
    @Size(min = 4, max = 32, message = "学号/工号长度需在4到32位之间")
    private String studentNo;

    @NotBlank(message = "校园邮箱不能为空")
    @Size(max = 64, message = "校园邮箱长度不能超过64位")
    private String campusEmail;

    private String college;

    @NotBlank(message = "邮箱验证码不能为空")
    private String verifyCode;

    private String avatar;
}

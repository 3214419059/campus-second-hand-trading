package com.campus.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理员登录请求 DTO
 */
@Data
public class AdminLoginDTO {

    @NotBlank(message = "管理员账号不能为空")
    private String accountNumber;

    @NotBlank(message = "管理员密码不能为空")
    private String adminPassword;
}

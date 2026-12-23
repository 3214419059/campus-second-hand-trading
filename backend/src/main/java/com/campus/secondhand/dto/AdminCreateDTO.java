package com.campus.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增管理员请求 DTO
 */
@Data
public class AdminCreateDTO {

    @NotBlank(message = "管理员账号不能为空")
    @Size(max = 16, message = "管理员账号长度不能超过16位")
    private String accountNumber;

    @NotBlank(message = "管理员密码不能为空")
    @Size(min = 6, max = 32, message = "管理员密码长度需在6到32位之间")
    private String adminPassword;

    @NotBlank(message = "管理员名称不能为空")
    @Size(max = 8, message = "管理员名称长度不能超过8位")
    private String adminName;
}

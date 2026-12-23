package com.campus.secondhand.vo;

import com.campus.secondhand.entity.Admin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员登录响应 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginVo {

    private String token;

    private Admin admin;
}

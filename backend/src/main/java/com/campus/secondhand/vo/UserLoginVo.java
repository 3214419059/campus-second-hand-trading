package com.campus.secondhand.vo;

import com.campus.secondhand.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 普通用户登录响应 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginVo {

    private String token;

    private User user;
}

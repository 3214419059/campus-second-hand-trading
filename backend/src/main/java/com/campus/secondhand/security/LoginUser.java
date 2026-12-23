package com.campus.secondhand.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 解析自 JWT 的当前登录主体信息（无状态，不存入 Redis）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    /**
     * 用户或管理员主键 ID
     */
    private Long id;

    /**
     * 用户昵称（管理员为管理员名称）
     */
    private String nickname;

    /**
     * 角色标识（USER / ADMIN）
     */
    private String role;

    /**
     * JWT 唯一标识（用于写入 Redis 黑名单）
     */
    private String jti;

    /**
     * 原始 Token 字符串
     */
    private String token;

    /**
     * Token 过期时间（用于计算黑名单剩余 TTL）
     */
    private Date expiration;

    /**
     * Token 签发时间戳（毫秒，用于与用户级撤销时间线精确比对）
     */
    private long issuedAtMillis;

    public LoginUser(Long id, String nickname, String role, String jti, String token, Date expiration) {
        this(id, nickname, role, jti, token, expiration, 0L);
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public boolean isUser() {
        return ROLE_USER.equals(role);
    }
}

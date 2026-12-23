package com.campus.secondhand.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 与 Redis 鉴权 Key 配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * HS256 签名密钥（至少 32 字节）
     */
    private String secret = "campus-secondhand-trading-jwt-secret-key-2026-hs256-secure";

    /**
     * Token 过期时间（毫秒），默认 24 小时
     */
    private long expiration = 86400000L;

    /**
     * Redis 黑名单相关 Key 的最大 TTL（毫秒），默认 24 小时，避免黑名单长期驻留造成 Redis 堆积
     */
    private long blacklistTtlMs = 86400000L;

    /**
     * Redis 中 Token 黑名单 Key 前缀
     */
    private String blacklistPrefix = "auth:token:blacklist:";

    /**
     * Redis 中用户活跃 Token 集合 Key 前缀（用于封号时批量拉黑该用户全部在线 Token）
     */
    private String activeUserTokensPrefix = "auth:token:active:user:";

    /**
     * Redis 中用户级 Token 撤销时间戳 Key 前缀（兜底拦截封号前签发的所有历史 Token）
     */
    private String revokedBeforeUserPrefix = "auth:token:revoked-before:user:";

    /**
     * Redis 中用户封禁状态标记 Key 前缀（用于鉴权 401 返回精准封禁提示）
     */
    private String bannedUserPrefix = "auth:user:banned:";

    /**
     * Redis 中普通用户登录身份信息 Key 前缀
     */
    private String loginUserPrefix = "auth:login:user:";

    /**
     * Redis 中管理员登录身份信息 Key 前缀
     */
    private String loginAdminPrefix = "auth:login:admin:";
}

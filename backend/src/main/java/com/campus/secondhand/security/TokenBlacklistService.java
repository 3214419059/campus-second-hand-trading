package com.campus.secondhand.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * JWT 黑名单与在线活跃 Token 管理服务：
 * 1. 记录普通用户活跃 Token 列表，管理员封号时可将其全部 jti 立即写入 Redis 黑名单；
 * 2. 同时写入用户级撤销时间线（revoked-before），兜底拦截封号前签发的全部历史 Token；
 * 3. Redis 黑名单统一设置不超过 24 小时（jwt.blacklist-ttl-ms）的 TTL，自动过期释放内存，防止 Redis 堆积。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final StringRedisTemplate stringRedisTemplate;
    private final JwtProperties jwtProperties;

    /**
     * 本地降级存储（仅在本地未启动 Redis 服务时兜底，避免开发调试直接崩溃）
     */
    private final Map<String, Long> fallbackBlacklist = new ConcurrentHashMap<>();
    private final Map<Long, Map<String, Long>> fallbackActiveUserTokens = new ConcurrentHashMap<>();
    private final Map<Long, Long> fallbackRevokedBefore = new ConcurrentHashMap<>();
    private final Map<Long, Long> fallbackBannedUsers = new ConcurrentHashMap<>();

    /**
     * 登记普通用户新签发的活跃 Token，便于管理员封号时精准批量拉黑
     */
    public void registerActiveToken(LoginUser loginUser) {
        if (loginUser == null || !loginUser.isUser() || loginUser.getId() == null
                || !StringUtils.hasText(loginUser.getJti()) || loginUser.getExpiration() == null) {
            return;
        }
        long expireAt = loginUser.getExpiration().getTime();
        long remainingMillis = expireAt - System.currentTimeMillis();
        if (remainingMillis <= 0) {
            return;
        }
        String activeKey = buildActiveUserTokensKey(loginUser.getId());
        try {
            stringRedisTemplate.opsForHash().put(activeKey, loginUser.getJti(), String.valueOf(expireAt));
            stringRedisTemplate.expire(activeKey, jwtProperties.getExpiration(), TimeUnit.MILLISECONDS);
            log.debug("已登记用户活跃 Token: userId={}, jti={}", loginUser.getId(), loginUser.getJti());
        } catch (DataAccessException e) {
            log.warn("Redis 不可用，活跃 Token 已降级至本地内存: {}", e.getMessage());
            fallbackActiveUserTokens
                    .computeIfAbsent(loginUser.getId(), k -> new ConcurrentHashMap<>())
                    .put(loginUser.getJti(), expireAt);
        }
    }

    /**
     * 将单条登录 Token 加入 Redis 黑名单，TTL 为 Token 剩余有效时间
     */
    public void blacklist(LoginUser loginUser) {
        if (loginUser == null || !StringUtils.hasText(loginUser.getJti()) || loginUser.getExpiration() == null) {
            return;
        }
        blacklistJti(loginUser.getJti(), loginUser.getExpiration().getTime());
        if (loginUser.isUser() && loginUser.getId() != null) {
            removeActiveToken(loginUser.getId(), loginUser.getJti());
        }
    }

    /**
     * 管理员封号时调用：
     * 1. 将该用户所有已登记的活跃 Token 全部写入 Redis 黑名单；
     * 2. 写入用户级撤销时间戳，兜底拦截此前签发的任意历史 Token；
     * 3. 写入封禁标记，便于鉴权拦截时返回明确封禁原因。
     *
     * @return 本次明确写入黑名单的活跃 Token 数量
     */
    public int blacklistAllUserTokens(Long userId) {
        if (userId == null) {
            return 0;
        }
        long now = System.currentTimeMillis();
        int blacklistedCount = 0;

        // 1. 拉黑该用户全部活跃 Token
        String activeKey = buildActiveUserTokensKey(userId);
        try {
            Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(activeKey);
            if (entries != null && !entries.isEmpty()) {
                for (Map.Entry<Object, Object> entry : entries.entrySet()) {
                    String jti = String.valueOf(entry.getKey());
                    long expireAt = parseLongSafe(String.valueOf(entry.getValue()), now + jwtProperties.getExpiration());
                    if (expireAt > now) {
                        blacklistJti(jti, expireAt);
                        blacklistedCount++;
                    }
                }
            }
            stringRedisTemplate.delete(activeKey);
        } catch (DataAccessException e) {
            log.warn("Redis 不可用，降级从本地内存批量拉黑用户 Token: userId={}, err={}", userId, e.getMessage());
            Map<String, Long> localTokens = fallbackActiveUserTokens.remove(userId);
            if (localTokens != null) {
                for (Map.Entry<String, Long> entry : localTokens.entrySet()) {
                    if (entry.getValue() > now) {
                        blacklistJti(entry.getKey(), entry.getValue());
                        blacklistedCount++;
                    }
                }
            }
        }

        // 2. 写入用户级撤销时间线 + 封禁状态标记（TTL 上限固定为 24 小时，避免 Redis 堆积）
        String revokedKey = buildRevokedBeforeKey(userId);
        String bannedKey = buildBannedUserKey(userId);
        long ttlMs = resolveBlacklistTtlMs();
        try {
            stringRedisTemplate.opsForValue().set(revokedKey, String.valueOf(now), ttlMs, TimeUnit.MILLISECONDS);
            stringRedisTemplate.opsForValue().set(bannedKey, "1", ttlMs, TimeUnit.MILLISECONDS);
        } catch (DataAccessException e) {
            log.warn("Redis 不可用，用户封禁撤销时间线已降级至本地内存: userId={}, err={}", userId, e.getMessage());
            fallbackRevokedBefore.put(userId, now);
            fallbackBannedUsers.put(userId, now + ttlMs);
        }

        log.info("用户封禁踢下线完成: userId={}, blacklistedTokens={}, revokedBefore={}",
                userId, blacklistedCount, now);
        return blacklistedCount;
    }

    /**
     * 管理员解封用户时清除封禁标记（旧的 jti 黑名单与历史撤销时间线保留，确保解封前旧 Token 不可复活）
     */
    public void clearUserBannedFlag(Long userId) {
        if (userId == null) {
            return;
        }
        String bannedKey = buildBannedUserKey(userId);
        try {
            stringRedisTemplate.delete(bannedKey);
        } catch (DataAccessException e) {
            log.warn("Redis 不可用，降级清除本地内存封禁标记: userId={}, err={}", userId, e.getMessage());
        }
        fallbackBannedUsers.remove(userId);
    }

    /**
     * 查询用户是否处于近期封禁状态（用于鉴权失败返回精准封禁提示）
     */
    public boolean isUserBanned(Long userId) {
        if (userId == null) {
            return false;
        }
        String bannedKey = buildBannedUserKey(userId);
        try {
            return Boolean.TRUE.equals(stringRedisTemplate.hasKey(bannedKey));
        } catch (DataAccessException e) {
            Long expireAt = fallbackBannedUsers.get(userId);
            if (expireAt == null) {
                return false;
            }
            if (expireAt <= System.currentTimeMillis()) {
                fallbackBannedUsers.remove(userId);
                return false;
            }
            return true;
        }
    }

    /**
     * 校验单个 jti 是否位于黑名单中
     */
    public boolean isBlacklisted(String jti) {
        if (!StringUtils.hasText(jti)) {
            return false;
        }
        String key = buildKey(jti);
        try {
            return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
        } catch (DataAccessException e) {
            log.warn("Redis 不可用，降级查询本地内存黑名单: {}", e.getMessage());
            Long expireAt = fallbackBlacklist.get(key);
            if (expireAt == null) {
                return false;
            }
            if (expireAt <= System.currentTimeMillis()) {
                fallbackBlacklist.remove(key);
                return false;
            }
            return true;
        }
    }

    /**
     * 综合校验 LoginUser 是否失效：
     * 1. 对应 jti 已被显式加入黑名单；
     * 2. 普通用户被封号，其 Token 签发时间早于封禁撤销时间线，或仍处于封禁状态。
     */
    public boolean isBlacklisted(LoginUser loginUser) {
        if (loginUser == null) {
            return true;
        }
        if (isBlacklisted(loginUser.getJti())) {
            return true;
        }
        if (loginUser.isUser() && loginUser.getId() != null) {
            if (isUserBanned(loginUser.getId())) {
                return true;
            }
            Long revokedBefore = getRevokedBefore(loginUser.getId());
            if (revokedBefore != null && loginUser.getIssuedAtMillis() < revokedBefore) {
                return true;
            }
        }
        return false;
    }

    private void blacklistJti(String jti, long expireAtMillis) {
        if (!StringUtils.hasText(jti)) {
            return;
        }
        long remainingMillis = expireAtMillis - System.currentTimeMillis();
        if (remainingMillis <= 0) {
            return;
        }
        long ttlMillis = Math.min(remainingMillis, resolveBlacklistTtlMs());
        String key = buildKey(jti);
        try {
            stringRedisTemplate.opsForValue().set(key, "1", ttlMillis, TimeUnit.MILLISECONDS);
            log.debug("Token 已写入 Redis 黑名单: key={}, ttlMs={}", key, ttlMillis);
        } catch (DataAccessException e) {
            log.warn("Redis 不可用，Token 黑名单已降级至本地内存（请确认本地 Redis 服务 6379 已启动）: {}", e.getMessage());
            fallbackBlacklist.put(key, System.currentTimeMillis() + ttlMillis);
        }
    }

    /**
     * 获取 Redis 黑名单最大 TTL（默认 24 小时 = 86400000 毫秒）
     */
    private long resolveBlacklistTtlMs() {
        long configured = jwtProperties.getBlacklistTtlMs();
        return configured > 0 ? configured : TimeUnit.HOURS.toMillis(24);
    }

    private void removeActiveToken(Long userId, String jti) {
        String activeKey = buildActiveUserTokensKey(userId);
        try {
            stringRedisTemplate.opsForHash().delete(activeKey, jti);
        } catch (DataAccessException e) {
            Map<String, Long> localTokens = fallbackActiveUserTokens.get(userId);
            if (localTokens != null) {
                localTokens.remove(jti);
            }
        }
    }

    private Long getRevokedBefore(Long userId) {
        String revokedKey = buildRevokedBeforeKey(userId);
        try {
            String val = stringRedisTemplate.opsForValue().get(revokedKey);
            if (!StringUtils.hasText(val)) {
                return null;
            }
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return null;
        } catch (DataAccessException e) {
            return fallbackRevokedBefore.get(userId);
        }
    }

    private long parseLongSafe(String raw, long defaultValue) {
        try {
            return Long.parseLong(raw.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private String buildKey(String jti) {
        return jwtProperties.getBlacklistPrefix() + jti;
    }

    private String buildActiveUserTokensKey(Long userId) {
        return jwtProperties.getActiveUserTokensPrefix() + userId;
    }

    private String buildRevokedBeforeKey(Long userId) {
        return jwtProperties.getRevokedBeforeUserPrefix() + userId;
    }

    private String buildBannedUserKey(Long userId) {
        return jwtProperties.getBannedUserPrefix() + userId;
    }
}

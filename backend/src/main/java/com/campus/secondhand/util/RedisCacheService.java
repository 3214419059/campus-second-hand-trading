package com.campus.secondhand.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 通用高频热点数据 Redis 缓存服务（Cache-Aside + 随机 TTL）
 * 首次访问回源数据库并写入 Redis，设置 [minTtlSeconds, maxTtlSeconds] 区间内的随机过期时间；
 * 写操作触发对应 Key 失效或列表版本号递增，保障业务数据实时一致性。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisCacheService {

    public static final String KEY_IDLE_DETAIL_PREFIX = "cache:idle:detail:";
    public static final String KEY_IDLE_LIST_VERSION = "cache:idle:list:ver";
    public static final String KEY_IDLE_LIST_PREFIX = "cache:idle:list:v";

    public static final String KEY_USER_PROFILE_PREFIX = "cache:user:profile:";
    public static final String KEY_IDLE_MESSAGE_PREFIX = "cache:message:idle:";

    public static final String KEY_WANTED_LIST_VERSION = "cache:wanted:list:ver";
    public static final String KEY_WANTED_LIST_PREFIX = "cache:wanted:list:v";

    public static final String KEY_STATS_TRADING = "cache:stats:trading";
    public static final String KEY_STATS_MONTHLY = "cache:stats:monthly";
    public static final String KEY_STATS_CATEGORY = "cache:stats:category";
    public static final String KEY_STATS_USER = "cache:stats:user";

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 首次访问加载并缓存对象（随机 TTL，单位：秒）
     */
    public <T> T getOrLoad(String key, Class<T> clazz, long minTtlSeconds, long maxTtlSeconds, Supplier<T> dbLoader) {
        String cachedJson = readString(key);
        if (StringUtils.hasText(cachedJson)) {
            try {
                T value = objectMapper.readValue(cachedJson, clazz);
                log.debug("Redis 缓存命中: key={}", key);
                return value;
            } catch (Exception e) {
                log.warn("反序列化 Redis 缓存失败，将回源数据库: key={}, err={}", key, e.getMessage());
            }
        }
        T loaded = dbLoader.get();
        if (loaded != null) {
            writeWithRandomTtl(key, loaded, minTtlSeconds, maxTtlSeconds);
        }
        return loaded;
    }

    /**
     * 首次访问加载并缓存泛型对象（如 PageVo<T>、List<T>、Map<String, Object>）
     */
    public <T> T getOrLoad(String key, TypeReference<T> typeRef, long minTtlSeconds, long maxTtlSeconds, Supplier<T> dbLoader) {
        String cachedJson = readString(key);
        if (StringUtils.hasText(cachedJson)) {
            try {
                T value = objectMapper.readValue(cachedJson, typeRef);
                log.debug("Redis 缓存命中: key={}", key);
                return value;
            } catch (Exception e) {
                log.warn("反序列化 Redis 泛型缓存失败，将回源数据库: key={}, err={}", key, e.getMessage());
            }
        }
        T loaded = dbLoader.get();
        if (loaded != null) {
            writeWithRandomTtl(key, loaded, minTtlSeconds, maxTtlSeconds);
        }
        return loaded;
    }

    /**
     * 计算 [minSeconds, maxSeconds] 闭区间内的随机 TTL（秒）
     */
    public long computeRandomTtlSeconds(long minSeconds, long maxSeconds) {
        long safeMin = Math.max(1L, minSeconds);
        long safeMax = Math.max(safeMin, maxSeconds);
        if (safeMin == safeMax) {
            return safeMin;
        }
        return ThreadLocalRandom.current().nextLong(safeMin, safeMax + 1);
    }

    /**
     * 读取缓存 Key 当前剩余过期时间（秒），用于监控与测试校验
     */
    public Long getExpireSeconds(String key) {
        try {
            return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (DataAccessException e) {
            return -2L;
        }
    }

    /**
     * 读取列表缓存版本号（默认 1）
     */
    public String getVersion(String versionKey) {
        String v = readString(versionKey);
        return StringUtils.hasText(v) ? v : "1";
    }

    /**
     * 原子递增列表缓存版本号，使旧条件组合的分页缓存立即逻辑失效
     */
    public void bumpVersion(String versionKey) {
        try {
            stringRedisTemplate.opsForValue().increment(versionKey);
            log.debug("Redis 列表缓存版本已递增: versionKey={}", versionKey);
        } catch (DataAccessException e) {
            log.warn("递增 Redis 缓存版本失败: versionKey={}, err={}", versionKey, e.getMessage());
        }
    }

    /**
     * 删除一个或多个指定缓存 Key
     */
    public void evict(String... keys) {
        if (keys == null || keys.length == 0) {
            return;
        }
        for (String key : keys) {
            if (!StringUtils.hasText(key)) {
                continue;
            }
            try {
                stringRedisTemplate.delete(key);
                log.debug("Redis 缓存已失效: key={}", key);
            } catch (DataAccessException e) {
                log.warn("删除 Redis 缓存失败: key={}, err={}", key, e.getMessage());
            }
        }
    }

    /**
     * 对复杂查询条件做 MD5 摘要，缩短 Redis Key 长度
     */
    public String hashQuery(String raw) {
        String safe = raw == null ? "" : raw;
        return DigestUtils.md5DigestAsHex(safe.getBytes(StandardCharsets.UTF_8));
    }

    // ==================== 业务领域快捷缓存 Key 与失效辅助方法 ====================

    public String idleDetailKey(Long idleId) {
        return KEY_IDLE_DETAIL_PREFIX + idleId;
    }

    public String idleListKey(String querySignature) {
        return KEY_IDLE_LIST_PREFIX + getVersion(KEY_IDLE_LIST_VERSION) + ":" + hashQuery(querySignature);
    }

    public String userProfileKey(Long userId) {
        return KEY_USER_PROFILE_PREFIX + userId;
    }

    public String idleMessageKey(Long idleId) {
        return KEY_IDLE_MESSAGE_PREFIX + idleId;
    }

    public String wantedListKey(String querySignature) {
        return KEY_WANTED_LIST_PREFIX + getVersion(KEY_WANTED_LIST_VERSION) + ":" + hashQuery(querySignature);
    }

    public void evictIdleDetail(Long idleId) {
        if (idleId != null) {
            evict(idleDetailKey(idleId));
        }
    }

    public void bumpIdleListVersion() {
        bumpVersion(KEY_IDLE_LIST_VERSION);
    }

    public void evictUserProfile(Long userId) {
        if (userId != null) {
            evict(userProfileKey(userId));
        }
    }

    public void evictIdleMessages(Long idleId) {
        if (idleId != null) {
            evict(idleMessageKey(idleId));
        }
    }

    public void bumpWantedListVersion() {
        bumpVersion(KEY_WANTED_LIST_VERSION);
    }

    public void evictStatsTrading() {
        evict(KEY_STATS_TRADING, KEY_STATS_MONTHLY);
    }

    public void evictStatsCategory() {
        evict(KEY_STATS_CATEGORY);
    }

    public void evictStatsUser() {
        evict(KEY_STATS_USER);
    }

    // ==================== 内部读写与事务回滚保护 ====================

    private String readString(String key) {
        if (!StringUtils.hasText(key)) {
            return null;
        }
        try {
            return stringRedisTemplate.opsForValue().get(key);
        } catch (DataAccessException e) {
            log.warn("读取 Redis 缓存失败，已回源数据库: key={}, err={}", key, e.getMessage());
            return null;
        }
    }

    private void writeWithRandomTtl(String key, Object value, long minTtlSeconds, long maxTtlSeconds) {
        long ttlSeconds = computeRandomTtlSeconds(minTtlSeconds, maxTtlSeconds);
        try {
            String json = objectMapper.writeValueAsString(value);
            stringRedisTemplate.opsForValue().set(key, json, ttlSeconds, TimeUnit.SECONDS);
            registerRollbackCleanup(key);
            log.debug("Redis 缓存已回填: key={}, ttlSec={}", key, ttlSeconds);
        } catch (Exception e) {
            log.warn("写入 Redis 缓存失败: key={}, err={}", key, e.getMessage());
        }
    }

    /**
     * 若当前方法位于数据库事务中且事务最终回滚，自动清理本次事务期间写入的缓存，防止脏读残留
     */
    private void registerRollbackCleanup(String key) {
        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        evict(key);
                    }
                }
            });
        }
    }
}

package com.campus.secondhand.security;

import com.campus.secondhand.entity.Admin;
import com.campus.secondhand.entity.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * Redis 登录身份信息缓存服务：保存登录后的普通用户与管理员脱敏信息，过期时间与 JWT 保持一致
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginSessionService {

    private final StringRedisTemplate stringRedisTemplate;
    private final JwtProperties jwtProperties;
    private final ObjectMapper objectMapper;

    /**
     * 保存普通用户登录身份信息到 Redis（自动脱敏，不存储密码）
     */
    public void saveUser(User user) {
        if (user == null || user.getId() == null) {
            return;
        }
        user.setUserPassword(null);
        String key = buildUserKey(user.getId());
        writeJson(key, user);
    }

    /**
     * 从 Redis 读取普通用户登录身份信息
     */
    public User getUser(Long userId) {
        if (userId == null) {
            return null;
        }
        return readJson(buildUserKey(userId), User.class);
    }

    /**
     * 删除 Redis 中普通用户登录身份信息（登出/改密/封禁时调用）
     */
    public void removeUser(Long userId) {
        if (userId == null) {
            return;
        }
        deleteKey(buildUserKey(userId));
    }

    /**
     * 保存管理员登录身份信息到 Redis（自动脱敏，不存储密码）
     */
    public void saveAdmin(Admin admin) {
        if (admin == null || admin.getId() == null) {
            return;
        }
        admin.setAdminPassword(null);
        String key = buildAdminKey(admin.getId());
        writeJson(key, admin);
    }

    /**
     * 从 Redis 读取管理员登录身份信息
     */
    public Admin getAdmin(Long adminId) {
        if (adminId == null) {
            return null;
        }
        return readJson(buildAdminKey(adminId), Admin.class);
    }

    /**
     * 删除 Redis 中管理员登录身份信息（登出时调用）
     */
    public void removeAdmin(Long adminId) {
        if (adminId == null) {
            return;
        }
        deleteKey(buildAdminKey(adminId));
    }

    private void writeJson(String key, Object value) {
        try {
            String json = objectMapper.writeValueAsString(value);
            stringRedisTemplate.opsForValue().set(
                    key, json, jwtProperties.getExpiration(), TimeUnit.MILLISECONDS);
            log.debug("登录身份信息已写入 Redis: key={}, ttlMs={}", key, jwtProperties.getExpiration());
        } catch (JsonProcessingException e) {
            log.error("序列化登录身份信息失败: key={}", key, e);
        } catch (DataAccessException e) {
            log.warn("写入 Redis 登录身份信息失败（请确认 Redis 服务正常）: key={}, err={}", key, e.getMessage());
        }
    }

    private <T> T readJson(String key, Class<T> clazz) {
        try {
            String json = stringRedisTemplate.opsForValue().get(key);
            if (!StringUtils.hasText(json)) {
                return null;
            }
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.warn("反序列化 Redis 登录身份信息失败: key={}", key, e);
            return null;
        } catch (DataAccessException e) {
            log.warn("读取 Redis 登录身份信息失败: key={}, err={}", key, e.getMessage());
            return null;
        }
    }

    private void deleteKey(String key) {
        try {
            stringRedisTemplate.delete(key);
            log.debug("已从 Redis 移除登录身份信息: key={}", key);
        } catch (DataAccessException e) {
            log.warn("删除 Redis 登录身份信息失败: key={}, err={}", key, e.getMessage());
        }
    }

    private String buildUserKey(Long userId) {
        return jwtProperties.getLoginUserPrefix() + userId;
    }

    private String buildAdminKey(Long adminId) {
        return jwtProperties.getLoginAdminPrefix() + adminId;
    }
}

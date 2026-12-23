package com.campus.secondhand.security;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.config.CampusAuthProperties;
import com.campus.secondhand.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 校园邮箱验证码服务（基于 Redis 存储，支持真实 SMTP 发信与开发环境模拟模式）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerifyCodeService {

    private static final String CODE_KEY_PREFIX = "auth:verify:code:";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final StringRedisTemplate stringRedisTemplate;
    private final CampusAuthProperties campusAuthProperties;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    private final Map<String, CodeEntry> fallbackStore = new ConcurrentHashMap<>();

    /**
     * 发送 6 位数字验证码并返回（真实发信模式返回 null，开发模式返回验证码方便测试展示）
     */
    public String sendCode(String scene, String email) {
        validateCampusEmail(email);
        String normalizedEmail = email.trim().toLowerCase();
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        String key = buildKey(scene, normalizedEmail);
        long ttlSeconds = campusAuthProperties.getCodeExpireSeconds();

        try {
            stringRedisTemplate.opsForValue().set(key, code, ttlSeconds, TimeUnit.SECONDS);
            log.info("校园验证码已存入 Redis: scene={}, email={}, ttl={}s", scene, normalizedEmail, ttlSeconds);
        } catch (DataAccessException e) {
            log.warn("Redis 不可用，验证码降级至本地内存: {}", e.getMessage());
            fallbackStore.put(key, new CodeEntry(code, System.currentTimeMillis() + ttlSeconds * 1000L));
        }

        if (campusAuthProperties.isMailEnabled()) {
            JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
            if (mailSender != null) {
                try {
                    SimpleMailMessage msg = new SimpleMailMessage();
                    msg.setTo(normalizedEmail);
                    msg.setSubject("【校园二手交易平台】邮箱验证码");
                    msg.setText("您好！您的验证码为：" + code + "，有效期 " + (ttlSeconds / 60) + " 分钟，请勿泄露给他人。");
                    mailSender.send(msg);
                    return null;
                } catch (Exception e) {
                    log.error("SMTP 邮件发送失败: email={}, err={}", normalizedEmail, e.getMessage());
                    throw new BusinessException(ErrorMsg.EMAIL_SEND_ERROR);
                }
            }
        }
        log.info("【开发模式校园验证码】scene={}, email={}, code={}", scene, normalizedEmail, code);
        return code;
    }

    /**
     * 校验并消费一次性验证码
     */
    public boolean verifyAndConsume(String scene, String email, String inputCode) {
        if (!StringUtils.hasText(email) || !StringUtils.hasText(inputCode)) {
            return false;
        }
        String key = buildKey(scene, email.trim().toLowerCase());
        String stored = null;
        boolean usedRedis = true;
        try {
            stored = stringRedisTemplate.opsForValue().get(key);
        } catch (DataAccessException e) {
            usedRedis = false;
            CodeEntry entry = fallbackStore.get(key);
            if (entry != null && entry.expireAt > System.currentTimeMillis()) {
                stored = entry.code;
            }
        }
        if (stored == null || !stored.equals(inputCode.trim())) {
            return false;
        }
        if (usedRedis) {
            try {
                stringRedisTemplate.delete(key);
            } catch (DataAccessException ignored) {}
        } else {
            fallbackStore.remove(key);
        }
        return true;
    }

    public void validateCampusEmail(String email) {
        if (!StringUtils.hasText(email) || !email.contains("@")) {
            throw new BusinessException(ErrorMsg.EMAIL_FORMAT_ERROR);
        }
        String suffix = campusAuthProperties.getEmailSuffix();
        if (StringUtils.hasText(suffix) && !email.trim().toLowerCase().endsWith(suffix.trim().toLowerCase())) {
            throw new BusinessException(ErrorMsg.EMAIL_FORMAT_ERROR,
                    "请使用以 " + suffix + " 结尾的校园邮箱");
        }
    }

    private String buildKey(String scene, String target) {
        String safeScene = StringUtils.hasText(scene) ? scene.trim().toLowerCase() : "login";
        return CODE_KEY_PREFIX + safeScene + ":" + target;
    }

    private record CodeEntry(String code, long expireAt) {}
}

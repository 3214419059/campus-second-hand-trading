package com.campus.secondhand.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 工具类：Payload 仅存放 id、nickname、role 及标准声明
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtProperties jwtProperties;

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成 JWT，Payload 中包含用户 id 与 nickname
     */
    public String generateToken(Long id, String nickname, String role) {
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        Date expireAt = new Date(nowMillis + jwtProperties.getExpiration());
        String jti = UUID.randomUUID().toString().replace("-", "");

        return Jwts.builder()
                .id(jti)
                .subject(String.valueOf(id))
                .claim("id", id)
                .claim("nickname", nickname)
                .claim("role", role)
                .claim("iatMs", nowMillis)
                .issuedAt(now)
                .expiration(expireAt)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 解析并校验 JWT，失效或非法返回 null
     */
    public LoginUser parseToken(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            Number idNum = claims.get("id", Number.class);
            String nickname = claims.get("nickname", String.class);
            String role = claims.get("role", String.class);
            if (idNum == null || !StringUtils.hasText(role)) {
                return null;
            }
            Number iatMsNum = claims.get("iatMs", Number.class);
            long issuedAtMillis = iatMsNum != null
                    ? iatMsNum.longValue()
                    : (claims.getIssuedAt() != null ? claims.getIssuedAt().getTime() : 0L);
            return new LoginUser(
                    idNum.longValue(),
                    nickname,
                    role,
                    claims.getId(),
                    token,
                    claims.getExpiration(),
                    issuedAtMillis
            );
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("JWT 解析或校验失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从请求头 Authorization: Bearer <token> 提取 Token
     */
    public String extractBearerToken(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(authHeader) && authHeader.startsWith(BEARER_PREFIX)) {
            return authHeader.substring(BEARER_PREFIX.length()).trim();
        }
        return null;
    }
}

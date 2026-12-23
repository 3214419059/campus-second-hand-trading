package com.campus.secondhand.filter;

import com.campus.secondhand.security.JwtUtil;
import com.campus.secondhand.security.LoginUser;
import com.campus.secondhand.security.TokenBlacklistService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT 无状态鉴权过滤器：解析请求头中的 Bearer Token，并校验其不在 Redis 黑名单中
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String ATTR_AUTH_BANNED_MSG = "AUTH_BANNED_MSG";

    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = jwtUtil.extractBearerToken(request);
        if (StringUtils.hasText(token)) {
            LoginUser loginUser = jwtUtil.parseToken(token);
            if (loginUser != null) {
                if (!tokenBlacklistService.isBlacklisted(loginUser)) {
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + loginUser.getRole());
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(loginUser, null, List.of(authority));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else if (loginUser.isUser() && tokenBlacklistService.isUserBanned(loginUser.getId())) {
                    request.setAttribute(ATTR_AUTH_BANNED_MSG, "您的账号已被管理员封禁，已强制下线");
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}

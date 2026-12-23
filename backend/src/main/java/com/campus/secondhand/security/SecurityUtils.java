package com.campus.secondhand.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前请求认证主体获取工具类
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser getCurrentLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }

    public static Long getCurrentUserId() {
        LoginUser loginUser = getCurrentLoginUser();
        return loginUser != null ? loginUser.getId() : null;
    }

    public static String getCurrentNickname() {
        LoginUser loginUser = getCurrentLoginUser();
        return loginUser != null ? loginUser.getNickname() : null;
    }

    public static boolean isAdmin() {
        LoginUser loginUser = getCurrentLoginUser();
        return loginUser != null && loginUser.isAdmin();
    }
}

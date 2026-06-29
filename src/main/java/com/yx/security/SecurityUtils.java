package com.yx.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Spring Security 上下文工具类
 * 提供获取当前登录用户信息的便捷方法
 */
public class SecurityUtils {

    /**
     * 获取当前登录用户的 UserDetails
     */
    public static LibraryUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LibraryUserDetails) {
            return (LibraryUserDetails) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * 获取当前登录用户的ID
     */
    public static Long getCurrentUserId() {
        LibraryUserDetails user = getCurrentUser();
        return user != null ? user.getUserId() : null;
    }

    /**
     * 获取当前登录用户的用户名
     */
    public static String getCurrentUsername() {
        LibraryUserDetails user = getCurrentUser();
        return user != null ? user.getUsername() : null;
    }

    /**
     * 获取当前登录用户的类型 (admin / reader)
     */
    public static String getCurrentUserType() {
        LibraryUserDetails user = getCurrentUser();
        return user != null ? user.getUserType() : null;
    }

    /**
     * 判断当前用户是否为管理员
     */
    public static boolean isAdmin() {
        return "admin".equals(getCurrentUserType());
    }

    /**
     * 判断当前用户是否为读者
     */
    public static boolean isReader() {
        return "reader".equals(getCurrentUserType());
    }

    /**
     * 判断当前用户是否已认证
     */
    public static boolean isAuthenticated() {
        return getCurrentUser() != null;
    }
}
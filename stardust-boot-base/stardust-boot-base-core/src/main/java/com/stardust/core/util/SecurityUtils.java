package com.stardust.core.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.stardust.common.model.LoginUser;

/**
 * 安全工具类
 */
public class SecurityUtils {

    /**
     * 获取当前登录用户信息
     */
    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof String) {
                LoginUser loginUser = new LoginUser();
                loginUser.setId((String) principal);
                Object details = authentication.getDetails();
                if (details instanceof String) {
                    loginUser.setUsername((String) details);
                }
                return loginUser;
            }
        }
        return null;
    }

    /**
     * 获取当前登录用户ID
     */
    public static String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof String) {
            return (String) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * 获取当前登录用户名
     */
    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Object details = authentication.getDetails();
            if (details instanceof String) {
                return (String) details;
            }
        }
        return null;
    }
}

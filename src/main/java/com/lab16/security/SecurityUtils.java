package com.lab16.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Security component for security handling.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * Returns current user id.
     */
    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            return null;
        }
        return loginUser.getUserId();
    }

    /**
     * Returns user id and fails when it is unavailable.
     */
    public static Long requireUserId() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new com.lab16.common.exception.BusinessException(401, "请先登录");
        }
        return userId;
    }
}

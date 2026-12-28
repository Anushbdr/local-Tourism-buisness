package com.smarttourism.security;

import com.smarttourism.enums.Role;
import com.smarttourism.exception.ForbiddenException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static CustomUserDetails getCurrentUserOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            return null;
        }
        return details;
    }

    public static CustomUserDetails requireCurrentUser() {
        CustomUserDetails user = getCurrentUserOrNull();
        if (user == null) {
            throw new ForbiddenException("Authentication required.");
        }
        return user;
    }

    public static Long requireCurrentUserId() {
        return requireCurrentUser().getId();
    }

    public static boolean isAdmin() {
        CustomUserDetails user = getCurrentUserOrNull();
        return user != null && user.getRole() == Role.ADMIN;
    }
}

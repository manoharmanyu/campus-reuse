package com.campusreuse.util;

import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Centralized session handling with session fixation protection (session ID regeneration on login).
 */
public final class SessionUtil {
    public static final String ATTR_USER_ID = "AUTH_USER_ID";
    public static final String ATTR_USER_ROLE = "AUTH_USER_ROLE";
    public static final String ATTR_USER_STATUS = "AUTH_USER_STATUS";
    public static final String ATTR_USER_NAME = "AUTH_USER_NAME";
    public static final String ATTR_USER_EMAIL = "AUTH_USER_EMAIL";
    public static final String ATTR_USER_COLLEGE = "AUTH_USER_COLLEGE";
    public static final String ATTR_FLASH_SUCCESS = "FLASH_SUCCESS";
    public static final String ATTR_FLASH_ERROR = "FLASH_ERROR";

    private SessionUtil() {}

    public static void establishLoginSession(HttpServletRequest request, User user) {
        HttpSession existing = request.getSession(false);
        if (existing != null) {
            existing.invalidate();
        }
        HttpSession fresh = request.getSession(true);
        request.changeSessionId();
        fresh.setMaxInactiveInterval(30 * 60); // 30 minutes
        bindUserAttributes(fresh, user);
        CsrfUtil.rotateToken(fresh);
    }

    public static void bindUserAttributes(HttpSession session, User user) {
        session.setAttribute(ATTR_USER_ID, user.getId());
        session.setAttribute(ATTR_USER_ROLE, user.getRole().name());
        session.setAttribute(ATTR_USER_STATUS, user.getAccountStatus().name());
        session.setAttribute(ATTR_USER_NAME, user.getFullName());
        session.setAttribute(ATTR_USER_EMAIL, user.getCollegeEmail());
        session.setAttribute(ATTR_USER_COLLEGE, user.getCollegeName());
    }

    public static Long getCurrentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        Object v = session.getAttribute(ATTR_USER_ID);
        return (v instanceof Long) ? (Long) v : null;
    }

    public static Enums.Role getCurrentUserRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        Object v = session.getAttribute(ATTR_USER_ROLE);
        if (v instanceof String s) {
            try {
                return Enums.Role.valueOf(s);
            } catch (IllegalArgumentException ignored) {}
        }
        return null;
    }

    public static boolean isAdmin(HttpServletRequest request) {
        return getCurrentUserRole(request) == Enums.Role.ADMIN;
    }

    public static void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static void setFlashSuccess(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(ATTR_FLASH_SUCCESS, message);
    }

    public static void setFlashError(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(ATTR_FLASH_ERROR, message);
    }

    public static void moveFlashToRequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return;
        Object ok = session.getAttribute(ATTR_FLASH_SUCCESS);
        if (ok != null) {
            request.setAttribute("flashSuccess", ok);
            session.removeAttribute(ATTR_FLASH_SUCCESS);
        }
        Object err = session.getAttribute(ATTR_FLASH_ERROR);
        if (err != null) {
            request.setAttribute("flashError", err);
            session.removeAttribute(ATTR_FLASH_ERROR);
        }
    }

    public static String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

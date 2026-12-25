package com.campusreuse.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Synchronizer Token Pattern CSRF defense with constant-time comparison.
 */
public final class CsrfUtil {
    public static final String SESSION_ATTR = "CSRF_TOKEN";
    public static final String FORM_PARAM = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-Token";

    private CsrfUtil() {}

    public static String ensureToken(HttpSession session) {
        String token = (String) session.getAttribute(SESSION_ATTR);
        if (token == null || token.length() < 32) {
            token = PasswordUtil.generateSecureToken(32);
            session.setAttribute(SESSION_ATTR, token);
        }
        return token;
    }

    public static String rotateToken(HttpSession session) {
        String token = PasswordUtil.generateSecureToken(32);
        session.setAttribute(SESSION_ATTR, token);
        return token;
    }

    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String expected = (String) session.getAttribute(SESSION_ATTR);
        if (expected == null || expected.isBlank()) {
            return false;
        }
        String supplied = request.getHeader(HEADER_NAME);
        if (supplied == null || supplied.isBlank()) {
            supplied = request.getParameter(FORM_PARAM);
        }
        if (supplied == null || supplied.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                supplied.getBytes(StandardCharsets.UTF_8)
        );
    }
}

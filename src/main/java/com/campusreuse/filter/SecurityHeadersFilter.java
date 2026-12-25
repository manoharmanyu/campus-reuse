package com.campusreuse.filter;

import com.campusreuse.util.CsrfUtil;
import com.campusreuse.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Applies defense-in-depth HTTP security headers (OWASP recommendations) on every response,
 * ensures a CSRF token exists for rendering forms, and moves flash messages to request scope.
 */
public class SecurityHeadersFilter implements Filter {

    private static final String CSP = String.join("; ",
            "default-src 'self'",
            "script-src 'self' https://cdn.jsdelivr.net",
            "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://fonts.googleapis.com",
            "font-src 'self' https://fonts.gstatic.com https://cdn.jsdelivr.net data:",
            "img-src 'self' data: blob:",
            "connect-src 'self'",
            "object-src 'none'",
            "base-uri 'self'",
            "form-action 'self'",
            "frame-ancestors 'self'"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        response.setHeader("Content-Security-Policy", CSP);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        response.setHeader("Permissions-Policy", "geolocation=(), microphone=(), camera=()");
        if (request.isSecure()) {
            response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }

        String path = request.getServletPath();
        if (path != null && (path.startsWith("/admin") || path.startsWith("/dashboard")
                || path.startsWith("/messages") || path.startsWith("/verification")
                || path.startsWith("/profile"))) {
            response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, private");
            response.setHeader("Pragma", "no-cache");
        }

        // Ensure CSRF token is available in JSP pages (skip static asset paths to avoid creating unnecessary sessions)
        if (path == null || (!path.startsWith("/assets/") && !path.startsWith("/media/"))) {
            HttpSession session = request.getSession(true);
            request.setAttribute("csrfToken", CsrfUtil.ensureToken(session));
            SessionUtil.moveFlashToRequest(request);
        }

        chain.doFilter(request, response);
    }
}

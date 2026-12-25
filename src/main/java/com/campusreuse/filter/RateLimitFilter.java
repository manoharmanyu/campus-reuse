package com.campusreuse.filter;

import com.campusreuse.util.JsonUtil;
import com.campusreuse.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sliding-window per-IP rate limiter for sensitive authentication, messaging, and mutation endpoints.
 */
public class RateLimitFilter implements Filter {

    private final ConcurrentHashMap<String, Deque<Long>> buckets = new ConcurrentHashMap<>();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String method = request.getMethod();
        String path = request.getServletPath();
        if (path == null || "GET".equalsIgnoreCase(method) && !path.startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }

        int limit = resolveLimitPerMinute(path, method);
        if (limit <= 0) {
            chain.doFilter(request, response);
            return;
        }

        String clientKey = SessionUtil.getClientIp(request) + "|" + bucketCategory(path);
        if (!allowRequest(clientKey, limit, 60_000L)) {
            response.setHeader("Retry-After", "60");
            if (isAjax(request)) {
                JsonUtil.writeError(response, 429, "Too many requests. Please slow down and try again shortly.");
            } else {
                response.setStatus(429);
                request.setAttribute("errorTitle", "Too Many Requests");
                request.setAttribute("errorMessage", "You have made too many requests in a short period. Please wait a minute and try again.");
                request.getRequestDispatcher("/WEB-INF/views/errors/403.jsp").forward(request, response);
            }
            return;
        }

        chain.doFilter(request, response);
    }

    private int resolveLimitPerMinute(String path, String method) {
        if (!"POST".equalsIgnoreCase(method)) return 0;
        if (path.equals("/login") || path.equals("/admin/login") || path.equals("/forgot-password") || path.equals("/reset-password")) {
            return 25;
        }
        if (path.equals("/register")) {
            return 15;
        }
        if (path.startsWith("/messages/send")) {
            return 30;
        }
        if (path.startsWith("/api/") || path.startsWith("/reports/")) {
            return 45;
        }
        return 60;
    }

    private String bucketCategory(String path) {
        if (path.contains("login") || path.contains("password")) return "auth";
        if (path.equals("/register")) return "register";
        if (path.startsWith("/messages")) return "messages";
        return "write";
    }

    private boolean allowRequest(String key, int maxRequests, long windowMs) {
        long now = System.currentTimeMillis();
        Deque<Long> q = buckets.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() > windowMs) {
                q.pollFirst();
            }
            if (q.size() >= maxRequests) {
                return false;
            }
            q.addLast(now);
            return true;
        }
    }

    private boolean isAjax(HttpServletRequest req) {
        String xrw = req.getHeader("X-Requested-With");
        String accept = req.getHeader("Accept");
        return "XMLHttpRequest".equalsIgnoreCase(xrw)
                || (accept != null && accept.contains("application/json"))
                || (req.getServletPath() != null && req.getServletPath().startsWith("/api/"));
    }
}

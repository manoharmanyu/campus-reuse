package com.campusreuse.filter;

import com.campusreuse.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.UUID;

/**
 * Structured request logging & correlation ID filter.
 * Assigns an X-Request-Id header and logs method, path, HTTP status, duration (ms),
 * and authenticated user ID without ever logging passwords, tokens, or sensitive PII.
 */
public class RequestLoggingFilter implements Filter {
    private static final Logger ACCESS_LOG = LoggerFactory.getLogger("com.campusreuse.access");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getServletPath();
        // Skip noisy static asset logging
        if (path != null && (path.startsWith("/assets/") || path.startsWith("/media/"))) {
            chain.doFilter(request, response);
            return;
        }

        String requestId = UUID.randomUUID().toString().substring(0, 12);
        response.setHeader("X-Request-Id", requestId);
        MDC.put("reqId", requestId);
        long startNs = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - startNs) / 1_000_000L;
            Long userId = SessionUtil.getCurrentUserId(request);
            ACCESS_LOG.info("reqId={} method={} path={} status={} durationMs={} userId={} ip={}",
                    requestId,
                    request.getMethod(),
                    path != null ? path : "/",
                    response.getStatus(),
                    durationMs,
                    userId != null ? userId : "anon",
                    SessionUtil.getClientIp(request));
            MDC.remove("reqId");
        }
    }
}

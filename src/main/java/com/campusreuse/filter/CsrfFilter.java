package com.campusreuse.filter;

import com.campusreuse.util.CsrfUtil;
import com.campusreuse.util.JsonUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Enforces Synchronizer Token Pattern CSRF protection on all state-changing HTTP methods.
 * Supports X-CSRF-Token header (AJAX) and _csrf parameter (forms & multipart query param).
 */
public class CsrfFilter implements Filter {
    private static final Logger LOG = LoggerFactory.getLogger(CsrfFilter.class);

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String method = request.getMethod();
        if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method)) {
            chain.doFilter(request, response);
            return;
        }

        if (!CsrfUtil.isValid(request)) {
            LOG.warn("Blocked CSRF check failure on {} {}", method, request.getRequestURI());
            String accept = request.getHeader("Accept");
            if ((accept != null && accept.contains("application/json"))
                    || "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
                    || (request.getServletPath() != null && request.getServletPath().startsWith("/api/"))) {
                JsonUtil.writeError(response, 403, "Invalid or expired security token. Please refresh the page.");
            } else {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.setAttribute("errorTitle", "Security Token Verification Failed");
                request.setAttribute("errorMessage", "Your form submission could not be verified (CSRF protection). Please go back, refresh the page, and try again.");
                request.getRequestDispatcher("/WEB-INF/views/errors/403.jsp").forward(request, response);
            }
            return;
        }

        chain.doFilter(request, response);
    }
}

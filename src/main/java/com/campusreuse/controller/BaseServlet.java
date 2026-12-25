package com.campusreuse.controller;

import com.campusreuse.config.AppConfig;
import com.campusreuse.dao.MessageDAO;
import com.campusreuse.dao.NotificationDAO;
import com.campusreuse.dao.UserDAO;
import com.campusreuse.model.User;
import com.campusreuse.service.ServiceException;
import com.campusreuse.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;

public abstract class BaseServlet extends HttpServlet {
    protected final Logger log = LoggerFactory.getLogger(getClass());
    private final UserDAO baseUserDAO = new UserDAO();
    private final NotificationDAO baseNotifDAO = new NotificationDAO();
    private final MessageDAO baseMsgDAO = new MessageDAO();

    protected void render(HttpServletRequest req, HttpServletResponse resp, String viewPath)
            throws ServletException, IOException {
        populateNavUser(req);
        populateSeoDefaults(req);
        req.getRequestDispatcher("/WEB-INF/views/" + viewPath).forward(req, resp);
    }

    protected void populateSeoDefaults(HttpServletRequest req) {
        String base = AppConfig.getBaseUrl();
        if (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        req.setAttribute("seoBaseUrl", base);

        String path = req.getServletPath() != null ? req.getServletPath() : "";
        if (req.getAttribute("seoCanonicalUrl") == null) {
            String qs = req.getQueryString();
            String canonical = base + path + (qs != null && path.equals("/listing") ? "?" + qs : "");
            req.setAttribute("seoCanonicalUrl", canonical);
        }
        if (req.getAttribute("seoDescription") == null) {
            req.setAttribute("seoDescription",
                    "Campus Reuse is the student-exclusive college marketplace to buy, sell, rent, or give away textbooks, laptops, cycles, lab gear, and hostel essentials within your verified campus.");
        }
        if (req.getAttribute("seoOgImage") == null) {
            req.setAttribute("seoOgImage", base + "/assets/images/demo/hero-campus.jpg");
        }
        if (req.getAttribute("seoRobots") == null) {
            boolean privateRoute = path.startsWith("/admin") || path.startsWith("/dashboard")
                    || path.startsWith("/messages") || path.startsWith("/requests")
                    || path.startsWith("/rentals") || path.startsWith("/notifications")
                    || path.startsWith("/saved") || path.startsWith("/transactions")
                    || path.startsWith("/verification") || path.startsWith("/profile/edit")
                    || path.startsWith("/listings/") || path.startsWith("/auth/")
                    || path.equals("/login") || path.equals("/register")
                    || path.equals("/forgot-password") || path.equals("/reset-password");
            req.setAttribute("seoRobots", privateRoute ? "noindex, nofollow" : "index, follow");
        }
        req.setAttribute("googleOAuthEnabled", AppConfig.isGoogleOAuthConfigured());
    }

    protected void populateNavUser(HttpServletRequest req) {
        if (req.getAttribute("currentUser") != null) {
            return;
        }
        Long uid = SessionUtil.getCurrentUserId(req);
        if (uid == null) return;
        try {
            baseUserDAO.findById(uid).ifPresent(u -> {
                req.setAttribute("currentUser", u);
                try {
                    req.setAttribute("unreadNotifCount", baseNotifDAO.countUnread(u.getId()));
                    req.setAttribute("unreadMsgCount", baseMsgDAO.countUnreadForUser(u.getId()));
                } catch (SQLException e) {
                    log.debug("Could not load nav badge counts", e);
                }
            });
        } catch (SQLException e) {
            log.debug("Could not load nav user", e);
        }
    }

    protected User requireCurrentUser(HttpServletRequest req) {
        User u = (User) req.getAttribute("currentUser");
        if (u == null) {
            throw new ServiceException(401, "Authentication required.");
        }
        return u;
    }

    /**
     * Prevents open redirect attacks by ensuring `next` is strictly a relative in-app path.
     */
    protected String sanitizeNextPath(String next, String fallback) {
        if (next == null || next.isBlank()) return fallback;
        String trimmed = next.trim();
        if (trimmed.startsWith("/") && !trimmed.startsWith("//") && !trimmed.contains("\\") && !trimmed.contains("://")) {
            return trimmed;
        }
        return fallback;
    }

    protected void handleError(HttpServletRequest req, HttpServletResponse resp, Exception e, String redirectPath)
            throws IOException, ServletException {
        if (e instanceof ServiceException se) {
            SessionUtil.setFlashError(req, se.getMessage());
            resp.sendRedirect(req.getContextPath() + redirectPath);
        } else {
            log.error("Unexpected error handling request {}", req.getRequestURI(), e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.getRequestDispatcher("/WEB-INF/views/errors/500.jsp").forward(req, resp);
        }
    }
}

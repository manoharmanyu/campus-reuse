package com.campusreuse.filter;

import com.campusreuse.dao.MessageDAO;
import com.campusreuse.dao.NotificationDAO;
import com.campusreuse.dao.UserDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import com.campusreuse.util.JsonUtil;
import com.campusreuse.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Protects authenticated routes, refreshes live account status from DB (preventing stale session privileges),
 * and immediately logs out SUSPENDED accounts.
 */
public class AuthFilter implements Filter {
    private final UserDAO userDAO = new UserDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final MessageDAO messageDAO = new MessageDAO();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        Long userId = SessionUtil.getCurrentUserId(request);
        if (userId == null) {
            handleUnauthenticated(request, response);
            return;
        }

        try {
            Optional<User> opt = userDAO.findById(userId);
            if (opt.isEmpty() || opt.get().getAccountStatus() == Enums.AccountStatus.SUSPENDED) {
                SessionUtil.logout(request);
                SessionUtil.setFlashError(request, "Your session has ended because this account is unavailable or suspended.");
                handleUnauthenticated(request, response);
                return;
            }
            User liveUser = opt.get();
            HttpSession session = request.getSession(false);
            if (session != null) {
                SessionUtil.bindUserAttributes(session, liveUser);
            }
            request.setAttribute("currentUser", liveUser);
            request.setAttribute("unreadNotifCount", notificationDAO.countUnread(liveUser.getId()));
            request.setAttribute("unreadMsgCount", messageDAO.countUnreadForUser(liveUser.getId()));
        } catch (SQLException e) {
            throw new ServletException("Database error while validating user session", e);
        }

        chain.doFilter(request, response);
    }

    private void handleUnauthenticated(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getServletPath();
        if ((path != null && path.startsWith("/api/"))
                || "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))) {
            JsonUtil.writeError(response, 401, "Please sign in to continue.");
            return;
        }
        String next = request.getRequestURI();
        if (request.getQueryString() != null) {
            next += "?" + request.getQueryString();
        }
        String ctx = request.getContextPath();
        if (next.startsWith(ctx)) {
            next = next.substring(ctx.length());
        }
        response.sendRedirect(ctx + "/login?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8));
    }
}

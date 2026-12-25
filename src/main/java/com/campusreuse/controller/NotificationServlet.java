package com.campusreuse.controller;

import com.campusreuse.dao.NotificationDAO;
import com.campusreuse.model.User;
import com.campusreuse.util.JsonUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(urlPatterns = {"/notifications", "/api/notifications/read"})
public class NotificationServlet extends BaseServlet {
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User me = requireCurrentUser(req);
            req.setAttribute("notifications", notificationDAO.findByUser(me.getId(), 50));
            req.setAttribute("pageTitle", "Notifications — Campus Reuse");
            render(req, resp, "notifications/index.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User me = requireCurrentUser(req);
            Long id = ValidationUtil.parsePositiveLong(req.getParameter("notificationId"));
            if (id != null) {
                notificationDAO.markRead(me.getId(), id);
            } else {
                notificationDAO.markAllRead(me.getId());
            }
            if ("/api/notifications/read".equals(req.getServletPath())
                    || "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"))) {
                JsonUtil.writeJson(resp, 200, Map.of("ok", true));
            } else {
                resp.sendRedirect(req.getContextPath() + "/notifications");
            }
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, "Could not update notifications.");
        }
    }
}

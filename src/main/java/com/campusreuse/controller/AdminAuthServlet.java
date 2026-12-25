package com.campusreuse.controller;

import com.campusreuse.model.User;
import com.campusreuse.service.AuthService;
import com.campusreuse.service.ServiceException;
import com.campusreuse.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/login"})
public class AdminAuthServlet extends BaseServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (SessionUtil.isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }
        req.setAttribute("pageTitle", "Administrator Login — Campus Reuse");
        render(req, resp, "admin/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("collegeEmail");
        String password = req.getParameter("password");
        try {
            User admin = authService.authenticate(email, password, true);
            SessionUtil.establishLoginSession(req, admin);
            SessionUtil.setFlashSuccess(req, "Signed in to Campus Reuse Administration.");
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("collegeEmail", email);
            req.setAttribute("pageTitle", "Administrator Login — Campus Reuse");
            render(req, resp, "admin/login.jsp");
        } catch (Exception e) {
            log.error("Admin login error", e);
            resp.sendError(500);
        }
    }
}

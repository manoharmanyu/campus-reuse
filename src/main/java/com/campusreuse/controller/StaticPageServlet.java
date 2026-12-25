package com.campusreuse.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/privacy", "/terms", "/help", "/refund-policy", "/cookie-policy"})
public class StaticPageServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/privacy" -> {
                req.setAttribute("pageTitle", "Privacy Policy — Campus Reuse");
                render(req, resp, "static/privacy.jsp");
            }
            case "/terms" -> {
                req.setAttribute("pageTitle", "Terms & Conditions — Campus Reuse");
                render(req, resp, "static/terms.jsp");
            }
            case "/refund-policy" -> {
                req.setAttribute("pageTitle", "Refund & Deposit Policy — Campus Reuse");
                render(req, resp, "static/refund-policy.jsp");
            }
            case "/cookie-policy" -> {
                req.setAttribute("pageTitle", "Cookie Policy — Campus Reuse");
                render(req, resp, "static/cookie-policy.jsp");
            }
            case "/help" -> {
                req.setAttribute("pageTitle", "Help & Support — Campus Reuse");
                render(req, resp, "static/help.jsp");
            }
            default -> resp.sendError(404);
        }
    }
}

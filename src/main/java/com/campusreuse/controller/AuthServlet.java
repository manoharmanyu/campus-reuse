package com.campusreuse.controller;

import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import com.campusreuse.service.AuthService;
import com.campusreuse.service.ServiceException;
import com.campusreuse.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

@WebServlet(urlPatterns = {"/register", "/login", "/logout", "/forgot-password", "/reset-password"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 512,
        maxFileSize = 6L * 1024 * 1024,
        maxRequestSize = 8L * 1024 * 1024
)
public class AuthServlet extends BaseServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/register" -> {
                if (SessionUtil.getCurrentUserId(req) != null) {
                    resp.sendRedirect(req.getContextPath() + "/dashboard");
                    return;
                }
                req.setAttribute("pageTitle", "Create Student Account — Campus Reuse");
                render(req, resp, "auth/register.jsp");
            }
            case "/login" -> {
                if (SessionUtil.getCurrentUserId(req) != null) {
                    resp.sendRedirect(req.getContextPath() + "/dashboard");
                    return;
                }
                req.setAttribute("next", sanitizeNextPath(req.getParameter("next"), "/dashboard"));
                req.setAttribute("pageTitle", "Student Login — Campus Reuse");
                render(req, resp, "auth/login.jsp");
            }
            case "/forgot-password" -> {
                req.setAttribute("pageTitle", "Reset Password — Campus Reuse");
                render(req, resp, "auth/forgot-password.jsp");
            }
            case "/reset-password" -> {
                req.setAttribute("token", req.getParameter("token"));
                req.setAttribute("pageTitle", "Set New Password — Campus Reuse");
                render(req, resp, "auth/reset-password.jsp");
            }
            case "/logout" -> {
                // Logout should be POST (CSRF-protected), redirect GET safely
                resp.sendRedirect(req.getContextPath() + "/");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/register" -> handleRegister(req, resp);
            case "/login" -> handleLogin(req, resp);
            case "/logout" -> {
                SessionUtil.logout(req);
                SessionUtil.setFlashSuccess(req, "You have been securely signed out.");
                resp.sendRedirect(req.getContextPath() + "/");
            }
            case "/forgot-password" -> handleForgotPassword(req, resp);
            case "/reset-password" -> handleResetPassword(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String ageConsent = req.getParameter("ageConsent");
            if (!"on".equalsIgnoreCase(ageConsent) && !"true".equalsIgnoreCase(ageConsent)) {
                throw new ServiceException(400, "Please confirm the age eligibility & Terms/Privacy Policy consent checkbox to register.");
            }
            Part idCardPart = req.getPart("studentIdCard");
            if (idCardPart == null || idCardPart.getSize() == 0) {
                throw new ServiceException(400, "Uploading your Student ID card is compulsory to register.");
            }
            try (InputStream idStream = idCardPart.getInputStream()) {
                User created = authService.registerStudent(
                        req.getParameter("fullName"),
                        req.getParameter("collegeEmail"),
                        req.getParameter("personalEmail"),
                        req.getParameter("mobileNumber"),
                        req.getParameter("collegeName"),
                        req.getParameter("department"),
                        req.getParameter("courseDegree"),
                        req.getParameter("academicYear"),
                        req.getParameter("studentRollNumber"),
                        req.getParameter("password"),
                        req.getParameter("confirmPassword"),
                        idStream
                );
                SessionUtil.establishLoginSession(req, created);
                SessionUtil.setFlashSuccess(req, "Account created! Your student ID card is now pending administrator verification.");
                resp.sendRedirect(req.getContextPath() + "/verification");
            }
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            preserveRegisterForm(req);
            req.setAttribute("pageTitle", "Create Student Account — Campus Reuse");
            render(req, resp, "auth/register.jsp");
        } catch (Exception e) {
            log.error("Registration failed", e);
            req.setAttribute("error", "Unable to complete registration. Please ensure your ID file is under 6 MB and try again.");
            preserveRegisterForm(req);
            render(req, resp, "auth/register.jsp");
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("collegeEmail");
        String password = req.getParameter("password");
        String next = sanitizeNextPath(req.getParameter("next"), "/dashboard");
        try {
            User user = authService.authenticate(email, password, false);
            SessionUtil.establishLoginSession(req, user);
            if (user.getRole() == Enums.Role.ADMIN) {
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
                return;
            }
            SessionUtil.setFlashSuccess(req, "Welcome back, " + user.getFullName() + "!");
            resp.sendRedirect(req.getContextPath() + next);
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("collegeEmail", email);
            req.setAttribute("next", next);
            req.setAttribute("pageTitle", "Student Login — Campus Reuse");
            render(req, resp, "auth/login.jsp");
        } catch (Exception e) {
            log.error("Login error", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void handleForgotPassword(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("collegeEmail");
        try {
            Optional<String> token = authService.createPasswordResetToken(email);
            req.setAttribute("resetRequested", true);
            // In local development (no external SMTP relay), expose the single-use link safely in server logs only
            // and provide a clear status banner without leaking whether an email exists.
            if (token.isPresent()) {
                log.info("LOCAL DEV PASSWORD RESET LINK: {}/reset-password?token={}",
                        req.getContextPath(), token.get());
            }
            req.setAttribute("pageTitle", "Reset Password — Campus Reuse");
            render(req, resp, "auth/forgot-password.jsp");
        } catch (Exception e) {
            log.error("Password reset request error", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void handleResetPassword(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String token = req.getParameter("token");
        try {
            authService.resetPasswordWithToken(token, req.getParameter("password"), req.getParameter("confirmPassword"));
            SessionUtil.setFlashSuccess(req, "Your password has been updated. Please sign in with your new password.");
            resp.sendRedirect(req.getContextPath() + "/login");
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("token", token);
            render(req, resp, "auth/reset-password.jsp");
        } catch (Exception e) {
            log.error("Password reset completion error", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void preserveRegisterForm(HttpServletRequest req) {
        for (String f : new String[]{"fullName", "collegeEmail", "personalEmail", "mobileNumber",
                "collegeName", "department", "courseDegree", "academicYear", "studentRollNumber"}) {
            req.setAttribute("form_" + f, req.getParameter(f));
        }
    }
}

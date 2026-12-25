package com.campusreuse.controller;

import com.campusreuse.dao.StudentVerificationDAO;
import com.campusreuse.model.User;
import com.campusreuse.service.ServiceException;
import com.campusreuse.service.VerificationService;
import com.campusreuse.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;

@WebServlet(urlPatterns = {"/verification", "/verification/upload"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 512,
        maxFileSize = 6L * 1024 * 1024,
        maxRequestSize = 8L * 1024 * 1024
)
public class VerificationServlet extends BaseServlet {
    private final StudentVerificationDAO verificationDAO = new StudentVerificationDAO();
    private final VerificationService verificationService = new VerificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = requireCurrentUser(req);
            req.setAttribute("latestVerification", verificationDAO.findLatestByUserId(user.getId()).orElse(null));
            req.setAttribute("pageTitle", "Student Verification — Campus Reuse");
            render(req, resp, "verification/status.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = requireCurrentUser(req);
            Part part = req.getPart("studentIdCard");
            if (part == null || part.getSize() == 0) {
                throw new ServiceException(400, "Please choose a valid JPG, PNG, or PDF student ID card.");
            }
            try (InputStream in = part.getInputStream()) {
                verificationService.resubmitStudentId(user.getId(), in);
            }
            SessionUtil.setFlashSuccess(req, "Your updated student ID card has been submitted securely for verification.");
            resp.sendRedirect(req.getContextPath() + "/verification");
        } catch (Exception e) {
            handleError(req, resp, e, "/verification");
        }
    }
}

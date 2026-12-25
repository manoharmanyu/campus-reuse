package com.campusreuse.controller;

import com.campusreuse.dao.AdminAuditLogDAO;
import com.campusreuse.dao.StudentVerificationDAO;
import com.campusreuse.model.StudentVerification;
import com.campusreuse.model.User;
import com.campusreuse.service.FileUploadService;
import com.campusreuse.util.SessionUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Serves sensitive Student ID verification documents strictly to authorized ADMIN users
 * from private storage OUTSIDE the public webroot, logging every access to admin_audit_logs.
 */
@WebServlet(urlPatterns = {"/admin/verification-doc"})
public class SecureDocumentServlet extends BaseServlet {
    private final StudentVerificationDAO verificationDAO = new StudentVerificationDAO();
    private final FileUploadService fileUploadService = new FileUploadService();
    private final AdminAuditLogDAO auditLogDAO = new AdminAuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long verificationId = ValidationUtil.parsePositiveLong(req.getParameter("id"));
        if (verificationId == null) {
            resp.sendError(400);
            return;
        }
        try {
            User admin = requireCurrentUser(req);
            Optional<StudentVerification> opt = verificationDAO.findById(verificationId);
            if (opt.isEmpty() || opt.get().getDocumentFilename() == null) {
                resp.sendError(404, "Verification document not available or already purged.");
                return;
            }
            StudentVerification sv = opt.get();
            Path file = fileUploadService.resolvePrivateVerificationFile(sv.getDocumentFilename());
            if (!Files.exists(file) || !Files.isRegularFile(file)) {
                resp.sendError(404);
                return;
            }

            auditLogDAO.logStandalone(admin.getId(), "VIEW_STUDENT_ID_DOCUMENT",
                    "STUDENT_VERIFICATION", sv.getId(),
                    "Viewed private ID document for user #" + sv.getUserId(),
                    SessionUtil.getClientIp(req));

            String mime = sv.getDocumentMimeType() != null ? sv.getDocumentMimeType() : "application/octet-stream";
            resp.setContentType(mime);
            resp.setHeader("Content-Disposition", "inline; filename=\"verification-" + sv.getId() + "\"");
            resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, private");
            resp.setHeader("X-Content-Type-Options", "nosniff");
            resp.setContentLengthLong(Files.size(file));
            Files.copy(file, resp.getOutputStream());
        } catch (Exception e) {
            log.error("Failed streaming private verification document id={}", verificationId, e);
            resp.sendError(500);
        }
    }
}

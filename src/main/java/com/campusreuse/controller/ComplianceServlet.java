package com.campusreuse.controller;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.dao.*;
import com.campusreuse.model.DataDeletionRequest;
import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import com.campusreuse.service.FileUploadService;
import com.campusreuse.service.ServiceException;
import com.campusreuse.util.SessionUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Privacy compliance endpoints:
 * - POST /privacy/delete-request : Student submits formal account & personal data deletion request
 * - GET  /email/unsubscribe?token=... : One-click email unsubscribe (no login needed)
 * - POST /admin/deletion-requests/process : Admin executes erasure (anonymizes user, purges ID docs, logs audit)
 */
@WebServlet(urlPatterns = {"/privacy/delete-request", "/email/unsubscribe", "/admin/deletion-requests/process"})
public class ComplianceServlet extends BaseServlet {
    private final DataDeletionRequestDAO deletionDAO = new DataDeletionRequestDAO();
    private final UserProfileDAO profileDAO = new UserProfileDAO();
    private final UserDAO userDAO = new UserDAO();
    private final StudentVerificationDAO verificationDAO = new StudentVerificationDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final AdminAuditLogDAO auditLogDAO = new AdminAuditLogDAO();
    private final FileUploadService fileUploadService = new FileUploadService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/email/unsubscribe".equals(req.getServletPath())) {
            resp.sendError(404);
            return;
        }
        String token = ValidationUtil.trimToNull(req.getParameter("token"));
        boolean unsubscribed = false;
        try {
            if (token != null) {
                unsubscribed = profileDAO.unsubscribeByToken(token);
            }
            req.setAttribute("unsubscribed", unsubscribed);
            req.setAttribute("pageTitle", "Email Preferences — Campus Reuse");
            render(req, resp, "static/unsubscribe.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            if ("/privacy/delete-request".equals(path)) {
                User me = requireCurrentUser(req);
                if (me.isAdmin()) {
                    throw new ServiceException(403, "Administrator accounts must be deprovisioned via infrastructure operations.");
                }
                if (deletionDAO.hasPendingForUser(me.getId())) {
                    throw new ServiceException(409, "You already have a pending data deletion request under review.");
                }
                String reason = ValidationUtil.trimToNull(req.getParameter("reason"));
                if (reason != null && reason.length() > 500) reason = reason.substring(0, 500);

                final String finalReason = reason;
                DatabaseConfig.inTransaction(conn -> {
                    deletionDAO.create(conn, me.getId(), finalReason);
                    notificationDAO.create(conn, me.getId(), "DATA_DELETION_REQUESTED",
                            "Data Deletion Request Received",
                            "We received your account and personal data deletion request. An administrator will process it within 7 days and purge your Student ID document.",
                            "/profile/edit");
                    return null;
                });

                SessionUtil.setFlashSuccess(req, "Your data deletion request has been logged. Our privacy team will permanently erase your personal data and ID documents.");
                resp.sendRedirect(req.getContextPath() + "/profile/edit");
            } else if ("/admin/deletion-requests/process".equals(path)) {
                User admin = requireCurrentUser(req);
                Long reqId = ValidationUtil.parsePositiveLong(req.getParameter("deletionRequestId"));
                if (reqId == null) throw new ServiceException(400, "Invalid deletion request ID.");
                DataDeletionRequest ddr = deletionDAO.findById(reqId)
                        .orElseThrow(() -> new ServiceException(404, "Deletion request not found."));
                if (!"PENDING".equals(ddr.getStatus())) {
                    throw new ServiceException(409, "Deletion request already processed.");
                }

                // Purge private Student ID file from disk if still present
                verificationDAO.findLatestByUserId(ddr.getUserId()).ifPresent(sv -> {
                    if (sv.getDocumentFilename() != null) {
                        fileUploadService.deletePrivateVerificationFile(sv.getDocumentFilename());
                    }
                });

                String ip = SessionUtil.getClientIp(req);
                DatabaseConfig.inTransaction(conn -> {
                    // Scrub PII while keeping referential transaction ledger integrity
                    String anonSql = """
                            UPDATE users
                            SET full_name = ?, college_email = ?, personal_email = NULL,
                                mobile_number = 'DELETED', student_roll_number = ?,
                                account_status = 'SUSPENDED'
                            WHERE id = ?
                            """;
                    try (var ps = conn.prepareStatement(anonSql)) {
                        ps.setString(1, "Deleted Student #" + ddr.getUserId());
                        ps.setString(2, "deleted_" + ddr.getUserId() + "@erased.campusreuse.local");
                        ps.setString(3, "ERASED-" + ddr.getUserId());
                        ps.setLong(4, ddr.getUserId());
                        ps.executeUpdate();
                    }
                    try (var ps = conn.prepareStatement("UPDATE user_profiles SET bio = NULL, profile_picture_path = NULL, campus_location = NULL, show_phone_to_verified = FALSE, show_email_to_verified = FALSE, email_notifications_opt_in = FALSE WHERE user_id = ?")) {
                        ps.setLong(1, ddr.getUserId());
                        ps.executeUpdate();
                    }
                    try (var ps = conn.prepareStatement("UPDATE student_verifications SET document_filename = NULL, document_mime_type = NULL, document_size_bytes = NULL, document_deleted_at = CURRENT_TIMESTAMP, status = 'PURGED' WHERE user_id = ?")) {
                        ps.setLong(1, ddr.getUserId());
                        ps.executeUpdate();
                    }
                    try (var ps = conn.prepareStatement("UPDATE listings SET status = 'REMOVED' WHERE seller_id = ? AND status IN ('AVAILABLE', 'UNAVAILABLE')")) {
                        ps.setLong(1, ddr.getUserId());
                        ps.executeUpdate();
                    }
                    deletionDAO.markProcessed(conn, reqId, "COMPLETED", admin.getId(), "PII anonymized & Student ID permanently purged.");
                    auditLogDAO.log(conn, admin.getId(), "EXECUTE_DATA_DELETION", "USER", ddr.getUserId(),
                            "Completed user-requested data erasure & private ID purge.", ip);
                    return null;
                });

                SessionUtil.setFlashSuccess(req, "User data anonymized and private ID documents permanently deleted.");
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard?tab=privacy");
            } else {
                resp.sendError(404);
            }
        } catch (Exception e) {
            handleError(req, resp, e, "/dashboard");
        }
    }
}

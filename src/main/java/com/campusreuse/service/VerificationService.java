package com.campusreuse.service;

import com.campusreuse.config.AppConfig;
import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.dao.AdminAuditLogDAO;
import com.campusreuse.dao.NotificationDAO;
import com.campusreuse.dao.StudentVerificationDAO;
import com.campusreuse.dao.UserDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.StudentVerification;
import com.campusreuse.model.User;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.List;

public class VerificationService {
    private final UserDAO userDAO = new UserDAO();
    private final StudentVerificationDAO verificationDAO = new StudentVerificationDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final AdminAuditLogDAO auditLogDAO = new AdminAuditLogDAO();
    private final FileUploadService fileUploadService = new FileUploadService();

    public void resubmitStudentId(long userId, InputStream studentIdStream) throws SQLException, IOException {
        User user = userDAO.findById(userId)
                .orElseThrow(() -> new ServiceException(404, "User account not found."));
        if (user.getAccountStatus() == Enums.AccountStatus.VERIFIED) {
            throw new ServiceException(400, "Your student account is already verified.");
        }
        if (user.getAccountStatus() == Enums.AccountStatus.SUSPENDED) {
            throw new ServiceException(403, "Suspended accounts cannot submit verification documents.");
        }

        FileUploadService.StoredDocument doc = fileUploadService.storePrivateStudentId(studentIdStream);
        try {
            DatabaseConfig.inTransaction(conn -> {
                StudentVerification sv = new StudentVerification();
                sv.setUserId(userId);
                sv.setDocumentFilename(doc.filename());
                sv.setDocumentMimeType(doc.mimeType());
                sv.setDocumentSizeBytes(doc.sizeBytes());
                sv.setDocumentSha256(doc.sha256());
                sv.setStatus(Enums.VerificationStatus.PENDING);
                verificationDAO.create(conn, sv);
                userDAO.updateAccountStatus(conn, userId, Enums.AccountStatus.PENDING_VERIFICATION);
                notificationDAO.create(conn, userId, "VERIFICATION_RESUBMITTED",
                        "New Student ID uploaded",
                        "Your updated student ID card is now in the verification queue.",
                        "/verification");
                return null;
            });
        } catch (SQLException | RuntimeException ex) {
            fileUploadService.deletePrivateVerificationFile(doc.filename());
            throw ex;
        }
    }

    public void reviewVerification(long adminId, long verificationId, boolean approve,
                                   String notes, String adminIp) throws SQLException {
        StudentVerification sv = verificationDAO.findById(verificationId)
                .orElseThrow(() -> new ServiceException(404, "Verification record not found."));

        if (sv.getStatus() != Enums.VerificationStatus.PENDING) {
            throw new ServiceException(409, "This verification submission has already been reviewed.");
        }

        String safeNotes = notes != null && notes.length() > 500 ? notes.substring(0, 500) : notes;

        DatabaseConfig.inTransaction(conn -> {
            Enums.VerificationStatus newVerStatus = approve ? Enums.VerificationStatus.APPROVED : Enums.VerificationStatus.REJECTED;
            Enums.AccountStatus newAccStatus = approve ? Enums.AccountStatus.VERIFIED : Enums.AccountStatus.REJECTED;

            verificationDAO.updateReviewDecision(conn, verificationId, newVerStatus, adminId, safeNotes);
            userDAO.updateAccountStatus(conn, sv.getUserId(), newAccStatus);

            String title = approve ? "Student Verification Approved!" : "Student Verification Rejected";
            String msg = approve
                    ? "Your student ID has been verified. You can now publish listings and trade on Campus Reuse."
                    : "Your student ID submission was rejected. " + (safeNotes != null && !safeNotes.isBlank() ? "Reason: " + safeNotes : "Please re-upload a clear college ID card.");

            notificationDAO.create(conn, sv.getUserId(),
                    approve ? "VERIFICATION_APPROVED" : "VERIFICATION_REJECTED",
                    title, msg, "/verification");

            auditLogDAO.log(conn, adminId,
                    approve ? "APPROVE_VERIFICATION" : "REJECT_VERIFICATION",
                    "STUDENT_VERIFICATION", verificationId,
                    "User #" + sv.getUserId() + " (" + sv.getStudentCollegeEmail() + "). Notes: " + (safeNotes != null ? safeNotes : "-"),
                    adminIp);
            return null;
        });
    }

    /**
     * Enforces the document retention policy by securely deleting Student ID files
     * older than the configured retention period (or immediately when explicitly triggered by admin for a single record).
     */
    public int purgeExpiredVerificationDocuments(long adminId, String adminIp) throws SQLException {
        int retentionDays = AppConfig.getIdRetentionDays();
        List<StudentVerification> eligible = verificationDAO.findDocumentsEligibleForRetentionPurge(retentionDays);
        int purged = 0;
        for (StudentVerification sv : eligible) {
            if (purgeSingleVerificationDocument(adminId, sv.getId(), adminIp, "Automated retention policy (" + retentionDays + " days)")) {
                purged++;
            }
        }
        return purged;
    }

    public boolean purgeSingleVerificationDocument(long adminId, long verificationId, String adminIp, String reason) throws SQLException {
        StudentVerification sv = verificationDAO.findById(verificationId)
                .orElseThrow(() -> new ServiceException(404, "Verification record not found."));
        if (sv.getDocumentFilename() == null) {
            return false;
        }
        fileUploadService.deletePrivateVerificationFile(sv.getDocumentFilename());
        DatabaseConfig.inTransaction(conn -> {
            verificationDAO.markDocumentPurged(conn, verificationId);
            auditLogDAO.log(conn, adminId, "PURGE_VERIFICATION_DOCUMENT",
                    "STUDENT_VERIFICATION", verificationId,
                    "Deleted private ID file for user #" + sv.getUserId() + ". Reason: " + reason,
                    adminIp);
            return null;
        });
        return true;
    }
}

package com.campusreuse.controller;

import com.campusreuse.dao.*;
import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import com.campusreuse.service.AdminService;
import com.campusreuse.service.ServiceException;
import com.campusreuse.service.VerificationService;
import com.campusreuse.util.SessionUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {
        "/admin/dashboard",
        "/admin/verifications/review",
        "/admin/verifications/purge-single",
        "/admin/retention/purge",
        "/admin/users/suspend",
        "/admin/listings/remove",
        "/admin/reports/resolve",
        "/admin/categories/create",
        "/admin/categories/toggle"
})
public class AdminServlet extends BaseServlet {
    private final AdminService adminService = new AdminService();
    private final VerificationService verificationService = new VerificationService();
    private final StudentVerificationDAO verificationDAO = new StudentVerificationDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ListingDAO listingDAO = new ListingDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final AdminAuditLogDAO auditLogDAO = new AdminAuditLogDAO();
    private final DataDeletionRequestDAO deletionDAO = new DataDeletionRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String activeTab = ValidationUtil.trimToNull(req.getParameter("tab"));
            if (activeTab == null) activeTab = "overview";

            req.setAttribute("activeTab", activeTab);
            req.setAttribute("metrics", adminService.getPlatformMetrics());
            req.setAttribute("pendingVerifications", verificationDAO.findByStatus(Enums.VerificationStatus.PENDING));
            req.setAttribute("approvedVerifications", verificationDAO.findByStatus(Enums.VerificationStatus.APPROVED));
            req.setAttribute("students", userDAO.findAllStudents(100, 0));
            req.setAttribute("allListings", listingDAO.findAllForAdmin(100, 0));
            req.setAttribute("reports", reportDAO.findAll());
            req.setAttribute("categories", categoryDAO.findAll());
            req.setAttribute("recentTransactions", transactionDAO.findAllForAdmin(100));
            req.setAttribute("auditLogs", auditLogDAO.findRecent(100));
            req.setAttribute("deletionRequests", deletionDAO.findAll());
            req.setAttribute("pageTitle", "Admin Dashboard — Campus Reuse");
            render(req, resp, "admin/dashboard.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/admin/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String tab = ValidationUtil.trimToNull(req.getParameter("tab"));
        String redirect = "/admin/dashboard" + (tab != null ? "?tab=" + tab : "");

        try {
            User admin = requireCurrentUser(req);
            String ip = SessionUtil.getClientIp(req);

            switch (path) {
                case "/admin/verifications/review" -> {
                    Long verId = ValidationUtil.parsePositiveLong(req.getParameter("verificationId"));
                    String decision = req.getParameter("decision");
                    if (verId == null || decision == null) throw new ServiceException(400, "Missing verification parameters.");
                    boolean approve = "approve".equalsIgnoreCase(decision);
                    verificationService.reviewVerification(admin.getId(), verId, approve, req.getParameter("reviewNotes"), ip);
                    SessionUtil.setFlashSuccess(req, approve ? "Student verified and approved." : "Student verification rejected.");
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?tab=verifications");
                }
                case "/admin/verifications/purge-single" -> {
                    Long verId = ValidationUtil.parsePositiveLong(req.getParameter("verificationId"));
                    if (verId == null) throw new ServiceException(400, "Invalid verification ID.");
                    boolean deleted = verificationService.purgeSingleVerificationDocument(admin.getId(), verId, ip, "Manual retention purge by admin");
                    SessionUtil.setFlashSuccess(req, deleted ? "Student ID file securely deleted per privacy policy." : "Document already purged.");
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?tab=verifications");
                }
                case "/admin/retention/purge" -> {
                    int count = verificationService.purgeExpiredVerificationDocuments(admin.getId(), ip);
                    SessionUtil.setFlashSuccess(req, "Retention sweep complete: " + count + " expired student ID document(s) permanently purged.");
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?tab=verifications");
                }
                case "/admin/users/suspend" -> {
                    Long targetId = ValidationUtil.parsePositiveLong(req.getParameter("userId"));
                    boolean suspend = "suspend".equalsIgnoreCase(req.getParameter("action"));
                    if (targetId == null) throw new ServiceException(400, "Invalid user ID.");
                    adminService.setUserSuspended(admin.getId(), targetId, suspend, req.getParameter("reason"), ip);
                    SessionUtil.setFlashSuccess(req, suspend ? "Student account suspended." : "Student account reinstated.");
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?tab=users");
                }
                case "/admin/listings/remove" -> {
                    Long listingId = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
                    if (listingId == null) throw new ServiceException(400, "Invalid listing ID.");
                    adminService.removeListing(admin.getId(), listingId, req.getParameter("reason"), ip);
                    SessionUtil.setFlashSuccess(req, "Listing removed and logged in audit trail.");
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?tab=listings");
                }
                case "/admin/reports/resolve" -> {
                    Long reportId = ValidationUtil.parsePositiveLong(req.getParameter("reportId"));
                    String statusRaw = req.getParameter("status");
                    if (reportId == null || statusRaw == null) throw new ServiceException(400, "Invalid report action.");
                    Enums.ReportStatus status = Enums.ReportStatus.valueOf(statusRaw.toUpperCase());
                    adminService.resolveReport(admin.getId(), reportId, status, req.getParameter("resolutionNotes"), ip);
                    SessionUtil.setFlashSuccess(req, "Report updated to " + status.getLabel() + ".");
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?tab=reports");
                }
                case "/admin/categories/create" -> {
                    Integer order = ValidationUtil.parsePositiveInt(req.getParameter("displayOrder"));
                    adminService.createCategory(admin.getId(), req.getParameter("name"),
                            req.getParameter("description"), req.getParameter("iconName"),
                            order != null ? order : 20, ip);
                    SessionUtil.setFlashSuccess(req, "Category added successfully.");
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?tab=categories");
                }
                case "/admin/categories/toggle" -> {
                    Integer catId = ValidationUtil.parsePositiveInt(req.getParameter("categoryId"));
                    boolean active = "true".equalsIgnoreCase(req.getParameter("active"));
                    if (catId == null) throw new ServiceException(400, "Invalid category ID.");
                    adminService.toggleCategory(admin.getId(), catId, active, ip);
                    SessionUtil.setFlashSuccess(req, "Category visibility updated.");
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?tab=categories");
                }
                default -> resp.sendError(404);
            }
        } catch (Exception e) {
            handleError(req, resp, e, redirect);
        }
    }
}

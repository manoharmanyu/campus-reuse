package com.campusreuse.service;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.dao.*;
import com.campusreuse.model.Category;
import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import com.campusreuse.util.ValidationUtil;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class AdminService {
    private final UserDAO userDAO = new UserDAO();
    private final ListingDAO listingDAO = new ListingDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final AdminAuditLogDAO auditLogDAO = new AdminAuditLogDAO();

    public Map<String, Integer> getPlatformMetrics() throws SQLException {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("totalStudents", userDAO.countAllStudents());
        stats.put("verifiedStudents", userDAO.countByStatus(Enums.AccountStatus.VERIFIED));
        stats.put("pendingVerifications", userDAO.countByStatus(Enums.AccountStatus.PENDING_VERIFICATION));
        stats.put("suspendedStudents", userDAO.countByStatus(Enums.AccountStatus.SUSPENDED));
        stats.put("availableListings", listingDAO.countByStatus(Enums.ListingStatus.AVAILABLE));
        stats.put("soldListings", listingDAO.countByStatus(Enums.ListingStatus.SOLD));
        stats.put("rentedListings", listingDAO.countByStatus(Enums.ListingStatus.RENTED));
        stats.put("givenAwayListings", listingDAO.countByStatus(Enums.ListingStatus.GIVEN_AWAY));
        stats.put("totalListings", listingDAO.countAllNonRemoved());
        stats.put("openReports", reportDAO.countOpen());
        stats.put("completedTransactions", transactionDAO.countCompleted());
        return stats;
    }

    public void setUserSuspended(long adminId, long targetUserId, boolean suspend, String reason, String adminIp) throws SQLException {
        User target = userDAO.findById(targetUserId)
                .orElseThrow(() -> new ServiceException(404, "User not found."));
        if (target.getRole() == Enums.Role.ADMIN) {
            throw new ServiceException(403, "Administrator accounts cannot be suspended via this action.");
        }
        Enums.AccountStatus next = suspend ? Enums.AccountStatus.SUSPENDED : Enums.AccountStatus.VERIFIED;
        DatabaseConfig.inTransaction(conn -> {
            userDAO.updateAccountStatus(conn, targetUserId, next);
            notificationDAO.create(conn, targetUserId,
                    suspend ? "ACCOUNT_SUSPENDED" : "ACCOUNT_REINSTATED",
                    suspend ? "Account Suspended" : "Account Reinstated",
                    suspend ? ("Your account was suspended. Reason: " + (reason != null ? reason : "Policy violation."))
                            : "Your Campus Reuse account has been reinstated.",
                    "/dashboard");
            auditLogDAO.log(conn, adminId, suspend ? "SUSPEND_USER" : "REINSTATE_USER",
                    "USER", targetUserId,
                    "Target: " + target.getCollegeEmail() + " | Reason: " + (reason != null ? reason : "-"),
                    adminIp);
            return null;
        });
    }

    public void removeListing(long adminId, long listingId, String reason, String adminIp) throws SQLException {
        var listing = listingDAO.findById(listingId)
                .orElseThrow(() -> new ServiceException(404, "Listing not found."));
        DatabaseConfig.inTransaction(conn -> {
            listingDAO.forceStatusByAdmin(conn, listingId, Enums.ListingStatus.REMOVED);
            notificationDAO.create(conn, listing.getSellerId(), "LISTING_REMOVED",
                    "Listing Removed by Moderator",
                    "Your listing \"" + listing.getTitle() + "\" was removed. Reason: " + (reason != null ? reason : "Community guidelines."),
                    "/my-listings");
            auditLogDAO.log(conn, adminId, "REMOVE_LISTING", "LISTING", listingId,
                    "Title: " + listing.getTitle() + " | Reason: " + (reason != null ? reason : "-"), adminIp);
            return null;
        });
    }

    public void resolveReport(long adminId, long reportId, Enums.ReportStatus status, String notes, String adminIp) throws SQLException {
        DatabaseConfig.inTransaction(conn -> {
            reportDAO.resolve(conn, reportId, status, adminId, notes);
            auditLogDAO.log(conn, adminId, "RESOLVE_REPORT", "REPORT", reportId,
                    "Status=" + status.name() + " | Notes: " + (notes != null ? notes : "-"), adminIp);
            return null;
        });
    }

    public void createCategory(long adminId, String name, String description, String iconName, int displayOrder, String adminIp) throws SQLException {
        if (!ValidationUtil.isValidLength(name, 2, 100)) {
            throw new ServiceException(400, "Category name must be 2-100 characters.");
        }
        DatabaseConfig.inTransaction(conn -> {
            Category c = new Category();
            c.setName(name.trim());
            c.setSlug(ValidationUtil.slugify(name));
            c.setDescription(ValidationUtil.trimToNull(description));
            c.setIconName(ValidationUtil.isBlank(iconName) ? "bi-box-seam" : iconName.trim());
            c.setDisplayOrder(displayOrder);
            c.setActive(true);
            int id = categoryDAO.create(conn, c);
            auditLogDAO.log(conn, adminId, "CREATE_CATEGORY", "CATEGORY", (long) id,
                    "Created category: " + c.getName(), adminIp);
            return null;
        });
    }

    public void toggleCategory(long adminId, int categoryId, boolean active, String adminIp) throws SQLException {
        DatabaseConfig.inTransaction(conn -> {
            categoryDAO.setActive(conn, categoryId, active);
            auditLogDAO.log(conn, adminId, active ? "ENABLE_CATEGORY" : "DISABLE_CATEGORY",
                    "CATEGORY", (long) categoryId, "Active=" + active, adminIp);
            return null;
        });
    }
}

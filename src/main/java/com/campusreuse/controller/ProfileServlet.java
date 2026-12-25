package com.campusreuse.controller;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.dao.DataDeletionRequestDAO;
import com.campusreuse.dao.ListingDAO;
import com.campusreuse.dao.ReviewDAO;
import com.campusreuse.dao.UserDAO;
import com.campusreuse.dao.UserProfileDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.User;
import com.campusreuse.model.UserProfile;
import com.campusreuse.service.FileUploadService;
import com.campusreuse.service.ServiceException;
import com.campusreuse.util.SessionUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

@WebServlet(urlPatterns = {"/profile", "/profile/edit"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 256,
        maxFileSize = 5L * 1024 * 1024,
        maxRequestSize = 6L * 1024 * 1024
)
public class ProfileServlet extends BaseServlet {
    private final UserDAO userDAO = new UserDAO();
    private final UserProfileDAO profileDAO = new UserProfileDAO();
    private final ListingDAO listingDAO = new ListingDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final DataDeletionRequestDAO deletionDAO = new DataDeletionRequestDAO();
    private final FileUploadService fileUploadService = new FileUploadService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            populateNavUser(req);
            User viewer = (User) req.getAttribute("currentUser");

            if ("/profile/edit".equals(path)) {
                User me = requireCurrentUser(req);
                UserProfile profile = profileDAO.findByUserId(me.getId()).orElse(new UserProfile());
                req.setAttribute("profile", profile);
                req.setAttribute("hasPendingDeletion", deletionDAO.hasPendingForUser(me.getId()));
                req.setAttribute("contactMethods", Enums.ContactMethod.values());
                req.setAttribute("pageTitle", "Edit Profile & Privacy — Campus Reuse");
                render(req, resp, "profile/edit.jsp");
                return;
            }

            if (viewer == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            Long targetId = ValidationUtil.parsePositiveLong(req.getParameter("id"));
            if (targetId == null) {
                targetId = viewer.getId();
            }

            Optional<User> opt = userDAO.findById(targetId);
            if (opt.isEmpty() || opt.get().getAccountStatus() == Enums.AccountStatus.SUSPENDED) {
                resp.sendError(404);
                return;
            }
            User target = opt.get();
            UserProfile profile = profileDAO.findByUserId(target.getId()).orElse(new UserProfile());
            boolean isSelf = viewer != null && viewer.getId() == target.getId();
            boolean viewerVerified = viewer != null && viewer.isVerified();

            req.setAttribute("profileUser", target);
            req.setAttribute("profile", profile);
            req.setAttribute("isSelf", isSelf);
            req.setAttribute("canSeeEmail", isSelf || (viewerVerified && profile.isShowEmailToVerified()));
            req.setAttribute("canSeePhone", isSelf || (viewerVerified && profile.isShowPhoneToVerified()));
            req.setAttribute("activeListings", listingDAO.findBySellerId(target.getId(), Enums.ListingStatus.AVAILABLE));
            req.setAttribute("soldListings", listingDAO.findBySellerId(target.getId(), Enums.ListingStatus.SOLD));
            req.setAttribute("rentedListings", listingDAO.findBySellerId(target.getId(), Enums.ListingStatus.RENTED));
            req.setAttribute("givenAwayListings", listingDAO.findBySellerId(target.getId(), Enums.ListingStatus.GIVEN_AWAY));
            req.setAttribute("reviews", reviewDAO.findReceivedByUser(target.getId()));
            req.setAttribute("avgRating", reviewDAO.averageRatingForUser(target.getId()));
            req.setAttribute("pageTitle", target.getFullName() + " — Student Profile");
            render(req, resp, "profile/view.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/profile/edit".equals(req.getServletPath())) {
            resp.sendError(405);
            return;
        }
        try {
            User me = requireCurrentUser(req);
            String fullName = req.getParameter("fullName");
            String personalEmail = req.getParameter("personalEmail");
            String mobileNumber = req.getParameter("mobileNumber");
            String department = req.getParameter("department");
            String courseDegree = req.getParameter("courseDegree");
            String academicYear = req.getParameter("academicYear");
            String bio = ValidationUtil.trimToNull(req.getParameter("bio"));
            String campusLocation = ValidationUtil.trimToNull(req.getParameter("campusLocation"));
            boolean showPhone = "on".equalsIgnoreCase(req.getParameter("showPhoneToVerified"))
                    || "true".equalsIgnoreCase(req.getParameter("showPhoneToVerified"));
            boolean showEmail = "on".equalsIgnoreCase(req.getParameter("showEmailToVerified"))
                    || "true".equalsIgnoreCase(req.getParameter("showEmailToVerified"));
            boolean emailOptIn = "on".equalsIgnoreCase(req.getParameter("emailNotificationsOptIn"))
                    || "true".equalsIgnoreCase(req.getParameter("emailNotificationsOptIn"));

            Enums.ContactMethod preferred = Enums.ContactMethod.IN_APP;
            String prefRaw = ValidationUtil.trimToNull(req.getParameter("preferredContactMethod"));
            if (prefRaw != null) {
                try { preferred = Enums.ContactMethod.valueOf(prefRaw.toUpperCase()); }
                catch (IllegalArgumentException ignored) {}
            }

            if (!ValidationUtil.isValidLength(fullName, 2, 120)
                    || (!ValidationUtil.isBlank(personalEmail) && !ValidationUtil.isValidEmail(personalEmail))
                    || !ValidationUtil.isValidPhone(mobileNumber)
                    || !ValidationUtil.isValidLength(department, 2, 120)
                    || !ValidationUtil.isValidLength(courseDegree, 2, 120)
                    || !ValidationUtil.isValidLength(academicYear, 1, 40)) {
                throw new ServiceException(400, "Please complete all required profile fields with valid values.");
            }
            if (bio != null && bio.length() > 500) {
                throw new ServiceException(400, "Bio must be 500 characters or fewer.");
            }

            String uploadedPicPath = null;
            Part picPart = req.getPart("profilePicture");
            if (picPart != null && picPart.getSize() > 0) {
                try (InputStream in = picPart.getInputStream()) {
                    uploadedPicPath = fileUploadService.storePublicImage(in, "profiles");
                }
            }

            final String finalPicPath = uploadedPicPath;
            final Enums.ContactMethod finalPreferred = preferred;

            // NOTE: account_status and role are NEVER touched here — students cannot edit verification status
            DatabaseConfig.inTransaction(conn -> {
                userDAO.updatePermittedStudentFields(conn, me.getId(), fullName.trim(),
                        ValidationUtil.isBlank(personalEmail) ? null : personalEmail.trim(),
                        mobileNumber.trim(), department.trim(),
                        courseDegree.trim(), academicYear.trim());

                UserProfile profile = new UserProfile();
                profile.setUserId(me.getId());
                profile.setProfilePicturePath(finalPicPath);
                profile.setBio(bio);
                profile.setCampusLocation(campusLocation);
                profile.setShowPhoneToVerified(showPhone);
                profile.setShowEmailToVerified(showEmail);
                profile.setPreferredContactMethod(finalPreferred);
                profile.setEmailNotificationsOptIn(emailOptIn);
                profileDAO.upsert(conn, profile);
                return null;
            });

            SessionUtil.setFlashSuccess(req, "Your profile and privacy settings have been updated.");
            resp.sendRedirect(req.getContextPath() + "/profile?id=" + me.getId());
        } catch (Exception e) {
            handleError(req, resp, e, "/profile/edit");
        }
    }
}

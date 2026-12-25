package com.campusreuse.controller;

import com.campusreuse.dao.*;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Listing;
import com.campusreuse.model.User;
import com.campusreuse.model.UserProfile;
import com.campusreuse.util.SessionUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet(urlPatterns = {"/listing"})
public class ListingDetailServlet extends BaseServlet {
    private final ListingDAO listingDAO = new ListingDAO();
    private final ListingImageDAO imageDAO = new ListingImageDAO();
    private final UserDAO userDAO = new UserDAO();
    private final UserProfileDAO profileDAO = new UserProfileDAO();
    private final SavedListingDAO savedDAO = new SavedListingDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = ValidationUtil.parsePositiveLong(req.getParameter("id"));
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            Optional<Listing> opt = listingDAO.findById(id);
            if (opt.isEmpty() || opt.get().getStatus() == Enums.ListingStatus.REMOVED) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            Listing listing = opt.get();
            listing.setImages(imageDAO.findByListingId(listing.getId()));
            listingDAO.incrementViewCount(listing.getId());

            User seller = userDAO.findById(listing.getSellerId()).orElse(null);
            UserProfile sellerProfile = seller != null ? profileDAO.findByUserId(seller.getId()).orElse(null) : null;

            populateNavUser(req);
            User viewer = (User) req.getAttribute("currentUser");
            boolean viewerIsVerified = viewer != null && viewer.isVerified();

            if (viewer != null) {
                listing.setSavedByCurrentUser(savedDAO.isSaved(viewer.getId(), listing.getId()));
            }

            // Privacy control: NEVER expose phone or email without seller consent AND verified viewer
            boolean canSeeEmail = viewerIsVerified && sellerProfile != null && sellerProfile.isShowEmailToVerified();
            boolean canSeePhone = viewerIsVerified && sellerProfile != null && sellerProfile.isShowPhoneToVerified();

            req.setAttribute("listing", listing);
            req.setAttribute("seller", seller);
            req.setAttribute("sellerProfile", sellerProfile);
            req.setAttribute("sellerAvgRating", seller != null ? reviewDAO.averageRatingForUser(seller.getId()) : 0.0);
            req.setAttribute("sellerReviews", seller != null ? reviewDAO.findReceivedByUser(seller.getId()) : java.util.List.of());
            req.setAttribute("canSeeEmail", canSeeEmail);
            req.setAttribute("canSeePhone", canSeePhone);
            req.setAttribute("isOwner", viewer != null && viewer.getId() == listing.getSellerId());
            req.setAttribute("pageTitle", listing.getTitle() + " (" + listing.getPriceDisplay() + ") — Campus Reuse");
            String descSnippet = listing.getDescription() != null && listing.getDescription().length() > 155
                    ? listing.getDescription().substring(0, 152) + "..." : listing.getDescription();
            req.setAttribute("seoDescription", listing.getListingType().getLabel() + " at " + listing.getCollegeName()
                    + " (" + listing.getProductCondition().getLabel() + "): " + descSnippet);
            req.setAttribute("seoOgType", "product");
            if (!listing.getImages().isEmpty()) {
                String base = com.campusreuse.config.AppConfig.getBaseUrl();
                if (base.endsWith("/")) base = base.substring(0, base.length() - 1);
                req.setAttribute("seoOgImage", base + listing.getImages().get(0).getImagePath());
            }
            render(req, resp, "marketplace/detail.jsp");
        } catch (SQLException e) {
            log.error("Failed loading listing detail id={}", id, e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}

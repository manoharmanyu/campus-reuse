package com.campusreuse.controller;

import com.campusreuse.dao.CategoryDAO;
import com.campusreuse.dao.ListingDAO;
import com.campusreuse.dao.ListingImageDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Listing;
import com.campusreuse.model.User;
import com.campusreuse.service.FileUploadService;
import com.campusreuse.service.ListingService;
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
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {
        "/listings/create", "/listings/edit", "/listings/status",
        "/listings/relist", "/listings/delete", "/my-listings"
})
@MultipartConfig(
        fileSizeThreshold = 1024 * 512,
        maxFileSize = 5L * 1024 * 1024,
        maxRequestSize = 22L * 1024 * 1024
)
public class ListingManageServlet extends BaseServlet {
    private final ListingService listingService = new ListingService();
    private final FileUploadService fileUploadService = new FileUploadService();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ListingDAO listingDAO = new ListingDAO();
    private final ListingImageDAO imageDAO = new ListingImageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            User user = requireCurrentUser(req);
            switch (path) {
                case "/listings/create" -> {
                    req.setAttribute("categories", categoryDAO.findAllActiveWithCounts());
                    req.setAttribute("conditions", Enums.ProductCondition.values());
                    req.setAttribute("rentalDurations", Enums.RentalDurationType.values());
                    req.setAttribute("defaultType", ValidationUtil.trimToNull(req.getParameter("type")));
                    req.setAttribute("pageTitle", "Create Listing — Campus Reuse");
                    render(req, resp, "listings/create.jsp");
                }
                case "/listings/edit" -> {
                    Long id = ValidationUtil.parsePositiveLong(req.getParameter("id"));
                    if (id == null) { resp.sendError(404); return; }
                    Listing listing = listingDAO.findById(id)
                            .orElseThrow(() -> new ServiceException(404, "Listing not found."));
                    if (listing.getSellerId() != user.getId()) {
                        resp.sendError(403);
                        return;
                    }
                    listing.setImages(imageDAO.findByListingId(listing.getId()));
                    req.setAttribute("listing", listing);
                    req.setAttribute("categories", categoryDAO.findAllActiveWithCounts());
                    req.setAttribute("conditions", Enums.ProductCondition.values());
                    req.setAttribute("rentalDurations", Enums.RentalDurationType.values());
                    req.setAttribute("pageTitle", "Edit Listing — Campus Reuse");
                    render(req, resp, "listings/edit.jsp");
                }
                case "/my-listings" -> {
                    String statusParam = ValidationUtil.trimToNull(req.getParameter("status"));
                    Enums.ListingStatus statusFilter = null;
                    if (statusParam != null) {
                        try { statusFilter = Enums.ListingStatus.valueOf(statusParam.toUpperCase()); }
                        catch (IllegalArgumentException ignored) {}
                    }
                    req.setAttribute("myListings", listingDAO.findBySellerId(user.getId(), statusFilter));
                    req.setAttribute("selectedStatus", statusParam);
                    req.setAttribute("pageTitle", "My Listings — Campus Reuse");
                    render(req, resp, "listings/my-listings.jsp");
                }
                default -> resp.sendError(404);
            }
        } catch (Exception e) {
            handleError(req, resp, e, "/my-listings");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            User user = requireCurrentUser(req);
            switch (path) {
                case "/listings/create" -> handleCreate(req, resp, user);
                case "/listings/edit" -> handleEdit(req, resp, user);
                case "/listings/status" -> {
                    Long id = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
                    String statusRaw = req.getParameter("status");
                    if (id == null || statusRaw == null) throw new ServiceException(400, "Invalid request.");
                    Enums.ListingStatus target = Enums.ListingStatus.valueOf(statusRaw.toUpperCase());
                    listingService.updateOwnerAvailability(user.getId(), id, target);
                    SessionUtil.setFlashSuccess(req, "Listing status updated to " + target.getLabel() + ".");
                    resp.sendRedirect(req.getContextPath() + "/my-listings");
                }
                case "/listings/relist" -> {
                    Long id = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
                    if (id == null) throw new ServiceException(400, "Missing listing ID.");
                    Listing relisted = listingService.relistCompletedItem(user.getId(), id);
                    SessionUtil.setFlashSuccess(req, "Item relisted as a fresh available listing!");
                    resp.sendRedirect(req.getContextPath() + "/listing?id=" + relisted.getId());
                }
                case "/listings/delete" -> {
                    Long id = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
                    if (id == null) throw new ServiceException(400, "Missing listing ID.");
                    listingService.updateOwnerAvailability(user.getId(), id, Enums.ListingStatus.REMOVED);
                    SessionUtil.setFlashSuccess(req, "Listing removed from marketplace.");
                    resp.sendRedirect(req.getContextPath() + "/my-listings");
                }
                default -> resp.sendError(404);
            }
        } catch (Exception e) {
            handleError(req, resp, e, "/my-listings");
        }
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp, User user) throws Exception {
        Integer categoryId = ValidationUtil.parsePositiveInt(req.getParameter("categoryId"));
        if (categoryId == null) throw new ServiceException(400, "Please choose a category.");

        Enums.ListingType type = parseEnum(Enums.ListingType.class, req.getParameter("listingType"), "listing type");
        Enums.ProductCondition cond = parseEnum(Enums.ProductCondition.class, req.getParameter("productCondition"), "product condition");
        BigDecimal price = type == Enums.ListingType.GIVEAWAY
                ? BigDecimal.ZERO
                : ValidationUtil.parseNonNegativeDecimal(req.getParameter("price"));
        Enums.RentalDurationType dur = null;
        if (type == Enums.ListingType.RENT) {
            dur = parseEnum(Enums.RentalDurationType.class, req.getParameter("rentalDurationType"), "rental duration");
        }
        BigDecimal deposit = ValidationUtil.parseNonNegativeDecimal(req.getParameter("securityDeposit"));

        List<String> imagePaths = processProductImages(req);
        if (imagePaths.isEmpty()) {
            throw new ServiceException(400, "Please upload at least one clear product photo (JPG or PNG).");
        }

        Listing created = listingService.createListing(
                user.getId(), categoryId,
                req.getParameter("title"),
                req.getParameter("brandModel"),
                req.getParameter("description"),
                type, cond,
                req.getParameter("itemAgeUsage"),
                price, dur,
                req.getParameter("customDurationLabel"),
                deposit,
                req.getParameter("rentalTerms"),
                req.getParameter("locationCampus"),
                imagePaths
        );
        SessionUtil.setFlashSuccess(req, "Your listing \"" + created.getTitle() + "\" is now live on Campus Reuse!");
        resp.sendRedirect(req.getContextPath() + "/listing?id=" + created.getId());
    }

    private void handleEdit(HttpServletRequest req, HttpServletResponse resp, User user) throws Exception {
        Long id = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
        Integer categoryId = ValidationUtil.parsePositiveInt(req.getParameter("categoryId"));
        if (id == null || categoryId == null) throw new ServiceException(400, "Invalid listing or category.");

        Enums.ProductCondition cond = parseEnum(Enums.ProductCondition.class, req.getParameter("productCondition"), "product condition");
        BigDecimal price = ValidationUtil.parseNonNegativeDecimal(req.getParameter("price"));
        String durRaw = ValidationUtil.trimToNull(req.getParameter("rentalDurationType"));
        Enums.RentalDurationType dur = durRaw != null ? parseEnum(Enums.RentalDurationType.class, durRaw, "rental duration") : null;
        BigDecimal deposit = ValidationUtil.parseNonNegativeDecimal(req.getParameter("securityDeposit"));

        List<String> newImages = processProductImages(req);

        listingService.editListing(
                user.getId(), id, categoryId,
                req.getParameter("title"),
                req.getParameter("brandModel"),
                req.getParameter("description"),
                cond,
                req.getParameter("itemAgeUsage"),
                price, dur,
                req.getParameter("customDurationLabel"),
                deposit,
                req.getParameter("rentalTerms"),
                req.getParameter("locationCampus"),
                newImages
        );
        SessionUtil.setFlashSuccess(req, "Listing updated successfully.");
        resp.sendRedirect(req.getContextPath() + "/listing?id=" + id);
    }

    private List<String> processProductImages(HttpServletRequest req) throws IOException, ServletException {
        List<String> paths = new ArrayList<>();
        int count = 0;
        for (Part part : req.getParts()) {
            if ("productImages".equals(part.getName()) && part.getSize() > 0) {
                if (++count > 4) {
                    throw new ServiceException(400, "You can upload up to 4 images per listing.");
                }
                try (InputStream in = part.getInputStream()) {
                    paths.add(fileUploadService.storePublicImage(in, "listings"));
                }
            }
        }
        return paths;
    }

    private <T extends Enum<T>> T parseEnum(Class<T> clazz, String raw, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            throw new ServiceException(400, "Missing " + fieldLabel + ".");
        }
        try {
            return Enum.valueOf(clazz, raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ServiceException(400, "Invalid " + fieldLabel + ".");
        }
    }
}

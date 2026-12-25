package com.campusreuse.service;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.dao.*;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Listing;
import com.campusreuse.model.ListingImage;
import com.campusreuse.model.User;
import com.campusreuse.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ListingService {
    private final UserDAO userDAO = new UserDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ListingDAO listingDAO = new ListingDAO();
    private final ListingImageDAO listingImageDAO = new ListingImageDAO();
    private final RentalRequestDAO rentalRequestDAO = new RentalRequestDAO();

    public Listing createListing(long sellerId, int categoryId, String title, String description,
                                 Enums.ListingType listingType, Enums.ProductCondition condition,
                                 BigDecimal price, Enums.RentalDurationType rentalDurationType,
                                 String customDurationLabel, BigDecimal securityDeposit,
                                 String rentalTerms, String locationCampus,
                                 List<String> uploadedImagePaths) throws SQLException {
        return createListing(sellerId, categoryId, title, null, description, listingType, condition, null,
                price, rentalDurationType, customDurationLabel, securityDeposit, rentalTerms, locationCampus, uploadedImagePaths);
    }

    public Listing createListing(long sellerId, int categoryId, String title, String brandModel, String description,
                                 Enums.ListingType listingType, Enums.ProductCondition condition, String itemAgeUsage,
                                 BigDecimal price, Enums.RentalDurationType rentalDurationType,
                                 String customDurationLabel, BigDecimal securityDeposit,
                                 String rentalTerms, String locationCampus,
                                 List<String> uploadedImagePaths) throws SQLException {

        User seller = requireVerifiedStudent(sellerId);
        if (uploadedImagePaths == null || uploadedImagePaths.isEmpty()) {
            throw new ServiceException(400, "At least one clear product photo must be uploaded before publishing a listing.");
        }
        validateListingFields(categoryId, title, description, listingType, condition, price,
                rentalDurationType, customDurationLabel, securityDeposit, rentalTerms, locationCampus);

        return DatabaseConfig.inTransaction(conn -> {
            Listing listing = new Listing();
            listing.setSellerId(seller.getId());
            listing.setCategoryId(categoryId);
            listing.setTitle(title.trim());
            listing.setBrandModel(ValidationUtil.trimToNull(brandModel));
            listing.setDescription(description.trim());
            listing.setListingType(listingType);
            listing.setProductCondition(condition);
            listing.setItemAgeUsage(ValidationUtil.trimToNull(itemAgeUsage));
            listing.setPrice(listingType == Enums.ListingType.GIVEAWAY ? BigDecimal.ZERO : price);
            if (listingType == Enums.ListingType.RENT) {
                listing.setRentalDurationType(rentalDurationType);
                listing.setCustomDurationLabel(ValidationUtil.trimToNull(customDurationLabel));
                listing.setSecurityDeposit(securityDeposit != null ? securityDeposit : BigDecimal.ZERO);
                listing.setRentalTerms(ValidationUtil.trimToNull(rentalTerms));
            }
            listing.setLocationCampus(locationCampus.trim());
            listing.setCollegeName(seller.getCollegeName());
            listing.setStatus(Enums.ListingStatus.AVAILABLE);
            listing.setDemo(false);

            long id = listingDAO.create(conn, listing);
            for (int i = 0; i < uploadedImagePaths.size(); i++) {
                listingImageDAO.addImage(conn, id, uploadedImagePaths.get(i), i == 0, i);
            }
            return listing;
        });
    }

    public void editListing(long sellerId, long listingId, int categoryId, String title, String description,
                            Enums.ProductCondition condition, BigDecimal price,
                            Enums.RentalDurationType rentalDurationType, String customDurationLabel,
                            BigDecimal securityDeposit, String rentalTerms, String locationCampus,
                            List<String> newImagePaths) throws SQLException {
        editListing(sellerId, listingId, categoryId, title, null, description, condition, null, price,
                rentalDurationType, customDurationLabel, securityDeposit, rentalTerms, locationCampus, newImagePaths);
    }

    public void editListing(long sellerId, long listingId, int categoryId, String title, String brandModel, String description,
                            Enums.ProductCondition condition, String itemAgeUsage, BigDecimal price,
                            Enums.RentalDurationType rentalDurationType, String customDurationLabel,
                            BigDecimal securityDeposit, String rentalTerms, String locationCampus,
                            List<String> newImagePaths) throws SQLException {

        requireVerifiedStudent(sellerId);

        Listing existing = listingDAO.findById(listingId)
                .orElseThrow(() -> new ServiceException(404, "Listing not found."));
        if (existing.getSellerId() != sellerId) {
            throw new ServiceException(403, "You do not have permission to edit this listing.");
        }
        if (existing.getStatus() == Enums.ListingStatus.SOLD
                || existing.getStatus() == Enums.ListingStatus.GIVEN_AWAY
                || existing.getStatus() == Enums.ListingStatus.RENTED
                || existing.getStatus() == Enums.ListingStatus.REMOVED) {
            throw new ServiceException(409, "Completed, rented, or removed listings cannot be edited directly. Use the relist workflow instead.");
        }

        validateListingFields(categoryId, title, description, existing.getListingType(), condition, price,
                rentalDurationType, customDurationLabel, securityDeposit, rentalTerms, locationCampus);

        DatabaseConfig.inTransaction(conn -> {
            existing.setCategoryId(categoryId);
            existing.setTitle(title.trim());
            existing.setBrandModel(ValidationUtil.trimToNull(brandModel));
            existing.setDescription(description.trim());
            existing.setProductCondition(condition);
            existing.setItemAgeUsage(ValidationUtil.trimToNull(itemAgeUsage));
            existing.setPrice(existing.getListingType() == Enums.ListingType.GIVEAWAY ? BigDecimal.ZERO : price);
            if (existing.getListingType() == Enums.ListingType.RENT) {
                existing.setRentalDurationType(rentalDurationType);
                existing.setCustomDurationLabel(ValidationUtil.trimToNull(customDurationLabel));
                existing.setSecurityDeposit(securityDeposit != null ? securityDeposit : BigDecimal.ZERO);
                existing.setRentalTerms(ValidationUtil.trimToNull(rentalTerms));
            }
            existing.setLocationCampus(locationCampus.trim());
            listingDAO.update(conn, existing);

            if (newImagePaths != null && !newImagePaths.isEmpty()) {
                List<ListingImage> current = listingImageDAO.findByListingId(listingId);
                int startOrder = current.size();
                for (int i = 0; i < newImagePaths.size(); i++) {
                    listingImageDAO.addImage(conn, listingId, newImagePaths.get(i),
                            current.isEmpty() && i == 0, startOrder + i);
                }
            }
            return null;
        });
    }

    /**
     * Owner status toggle:
     * - Owners may mark an AVAILABLE listing as UNAVAILABLE manually, or UNAVAILABLE back to AVAILABLE.
     * - Owners CANNOT mark SOLD or GIVEN_AWAY items back to AVAILABLE (must use relistListing).
     * - Owners CANNOT mark RENTED items back to AVAILABLE while an active rental exists.
     */
    public void updateOwnerAvailability(long sellerId, long listingId, Enums.ListingStatus requestedStatus) throws SQLException {
        DatabaseConfig.inTransaction(conn -> {
            Listing listing = listingDAO.findByIdForUpdate(conn, listingId)
                    .orElseThrow(() -> new ServiceException(404, "Listing not found."));
            if (listing.getSellerId() != sellerId) {
                throw new ServiceException(403, "You do not own this listing.");
            }
            if (listing.getStatus() == Enums.ListingStatus.SOLD || listing.getStatus() == Enums.ListingStatus.GIVEN_AWAY) {
                throw new ServiceException(409, "Completed transactions cannot be toggled back to Available. Please use the Relist Item workflow.");
            }
            if (listing.getStatus() == Enums.ListingStatus.RENTED || rentalRequestDAO.hasActiveRentalForListing(conn, listingId)) {
                throw new ServiceException(409, "This item has an active rental and cannot be marked available until the rental is completed.");
            }
            if (listing.getStatus() == Enums.ListingStatus.RESERVED) {
                throw new ServiceException(409, "This item is currently reserved for a student request.");
            }
            if (requestedStatus != Enums.ListingStatus.UNAVAILABLE
                    && requestedStatus != Enums.ListingStatus.AVAILABLE
                    && requestedStatus != Enums.ListingStatus.REMOVED) {
                throw new ServiceException(400, "Unsupported manual status change.");
            }
            listingDAO.transitionStatus(conn, listingId, listing.getStatus(), requestedStatus, true);
            return null;
        });
    }

    /**
     * Authorized relisting workflow: creates a fresh AVAILABLE listing linked to the prior SOLD/GIVEN_AWAY/UNAVAILABLE item
     * so historical transaction records remain immutable and auditable.
     */
    public Listing relistCompletedItem(long sellerId, long sourceListingId) throws SQLException {
        User seller = requireVerifiedStudent(sellerId);

        return DatabaseConfig.inTransaction(conn -> {
            Listing src = listingDAO.findByIdForUpdate(conn, sourceListingId)
                    .orElseThrow(() -> new ServiceException(404, "Original listing not found."));
            if (src.getSellerId() != seller.getId()) {
                throw new ServiceException(403, "You can only relist your own items.");
            }
            if (src.getStatus() == Enums.ListingStatus.AVAILABLE || src.getStatus() == Enums.ListingStatus.RESERVED || src.getStatus() == Enums.ListingStatus.RENTED) {
                throw new ServiceException(409, "This listing is already active.");
            }

            Listing clone = new Listing();
            clone.setSellerId(seller.getId());
            clone.setCategoryId(src.getCategoryId());
            clone.setTitle(src.getTitle());
            clone.setDescription(src.getDescription());
            clone.setListingType(src.getListingType());
            clone.setProductCondition(src.getProductCondition());
            clone.setPrice(src.getPrice());
            clone.setRentalDurationType(src.getRentalDurationType());
            clone.setCustomDurationLabel(src.getCustomDurationLabel());
            clone.setSecurityDeposit(src.getSecurityDeposit());
            clone.setRentalTerms(src.getRentalTerms());
            clone.setLocationCampus(src.getLocationCampus());
            clone.setCollegeName(seller.getCollegeName());
            clone.setStatus(Enums.ListingStatus.AVAILABLE);
            clone.setRelistedFromListingId(src.getId());
            clone.setDemo(false);

            long newId = listingDAO.create(conn, clone);
            List<ListingImage> imgs = listingImageDAO.findByListingId(sourceListingId);
            for (ListingImage img : imgs) {
                listingImageDAO.addImage(conn, newId, img.getImagePath(), img.isPrimary(), img.getDisplayOrder());
            }
            return clone;
        });
    }

    public User requireVerifiedStudent(long userId) throws SQLException {
        User user = userDAO.findById(userId)
                .orElseThrow(() -> new ServiceException(401, "Account not found."));
        if (user.getAccountStatus() != Enums.AccountStatus.VERIFIED) {
            throw new ServiceException(403, "Only verified students can perform this marketplace action.");
        }
        return user;
    }

    private void validateListingFields(int categoryId, String title, String description,
                                       Enums.ListingType listingType, Enums.ProductCondition condition,
                                       BigDecimal price, Enums.RentalDurationType rentalDurationType,
                                       String customDurationLabel, BigDecimal securityDeposit,
                                       String rentalTerms, String locationCampus) throws SQLException {
        if (categoryDAO.findById(categoryId).isEmpty()) {
            throw new ServiceException(400, "Please select a valid product category.");
        }
        if (!ValidationUtil.isValidLength(title, 4, 180)) {
            throw new ServiceException(400, "Product title must be between 4 and 180 characters.");
        }
        if (!ValidationUtil.isValidLength(description, 10, 4000)) {
            throw new ServiceException(400, "Product description must be at least 10 characters.");
        }
        if (listingType == null || condition == null) {
            throw new ServiceException(400, "Listing type and product condition are required.");
        }
        if (!ValidationUtil.isValidLength(locationCampus, 2, 150)) {
            throw new ServiceException(400, "Campus / pickup location is required.");
        }
        if (listingType == Enums.ListingType.SELL) {
            if (price == null || price.compareTo(BigDecimal.ONE) < 0) {
                throw new ServiceException(400, "Selling price must be at least ₹1.");
            }
        } else if (listingType == Enums.ListingType.RENT) {
            if (price == null || price.compareTo(BigDecimal.ONE) < 0) {
                throw new ServiceException(400, "Rental price must be at least ₹1.");
            }
            if (rentalDurationType == null) {
                throw new ServiceException(400, "Rental duration type is required.");
            }
            if (rentalDurationType == Enums.RentalDurationType.CUSTOM && ValidationUtil.isBlank(customDurationLabel)) {
                throw new ServiceException(400, "Please specify the custom rental duration (e.g., Per Semester).");
            }
            if (securityDeposit != null && securityDeposit.compareTo(BigDecimal.ZERO) < 0) {
                throw new ServiceException(400, "Security deposit cannot be negative.");
            }
        }
    }
}

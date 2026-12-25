package com.campusreuse.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Listing {
    private long id;
    private long sellerId;
    private int categoryId;
    private String title;
    private String brandModel;
    private String description;
    private Enums.ListingType listingType;
    private Enums.ProductCondition productCondition;
    private String itemAgeUsage;
    private BigDecimal price = BigDecimal.ZERO;
    private Enums.RentalDurationType rentalDurationType;
    private String customDurationLabel;
    private BigDecimal securityDeposit;
    private String rentalTerms;
    private String locationCampus;
    private String collegeName;
    private Enums.ListingStatus status = Enums.ListingStatus.AVAILABLE;
    private Long reservedByUserId;
    private Timestamp reservedUntil;
    private Long relistedFromListingId;
    private boolean demo;
    private int viewCount;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined fields for presentation
    private String categoryName;
    private String categorySlug;
    private String sellerName;
    private String sellerDepartment;
    private String sellerAcademicYear;
    private Enums.AccountStatus sellerAccountStatus;
    private String primaryImagePath;
    private List<ListingImage> images = new ArrayList<>();
    private boolean savedByCurrentUser;

    public boolean isAvailable() {
        return status == Enums.ListingStatus.AVAILABLE;
    }

    /**
     * Provision to Buy / Rent / Claim is ONLY enabled when a real (non-demo) product
     * has been uploaded with at least one verified product photo and is currently AVAILABLE.
     */
    public boolean isHasUploadedPhoto() {
        return (images != null && !images.isEmpty())
                || (primaryImagePath != null && !primaryImagePath.isBlank());
    }

    public boolean isBuyProvisionEnabled() {
        return isAvailable() && !demo && isHasUploadedPhoto();
    }

    public boolean isCompletedOutcome() {
        return status == Enums.ListingStatus.SOLD || status == Enums.ListingStatus.GIVEN_AWAY;
    }

    public String getPriceDisplay() {
        if (listingType == Enums.ListingType.GIVEAWAY) {
            return "FREE";
        }
        String formatted = String.format("₹%,.0f", price != null ? price : BigDecimal.ZERO);
        if (listingType == Enums.ListingType.RENT && rentalDurationType != null) {
            return switch (rentalDurationType) {
                case DAILY -> formatted + " / day";
                case WEEKLY -> formatted + " / week";
                case MONTHLY -> formatted + " / month";
                case CUSTOM -> formatted + (customDurationLabel != null && !customDurationLabel.isBlank()
                        ? " / " + customDurationLabel : " (custom)");
            };
        }
        return formatted;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getSellerId() { return sellerId; }
    public void setSellerId(long sellerId) { this.sellerId = sellerId; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getBrandModel() { return brandModel; }
    public void setBrandModel(String brandModel) { this.brandModel = brandModel; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Enums.ListingType getListingType() { return listingType; }
    public void setListingType(Enums.ListingType listingType) { this.listingType = listingType; }
    public Enums.ProductCondition getProductCondition() { return productCondition; }
    public void setProductCondition(Enums.ProductCondition productCondition) { this.productCondition = productCondition; }
    public String getItemAgeUsage() { return itemAgeUsage; }
    public void setItemAgeUsage(String itemAgeUsage) { this.itemAgeUsage = itemAgeUsage; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Enums.RentalDurationType getRentalDurationType() { return rentalDurationType; }
    public void setRentalDurationType(Enums.RentalDurationType rentalDurationType) { this.rentalDurationType = rentalDurationType; }
    public String getCustomDurationLabel() { return customDurationLabel; }
    public void setCustomDurationLabel(String customDurationLabel) { this.customDurationLabel = customDurationLabel; }
    public BigDecimal getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }
    public String getRentalTerms() { return rentalTerms; }
    public void setRentalTerms(String rentalTerms) { this.rentalTerms = rentalTerms; }
    public String getLocationCampus() { return locationCampus; }
    public void setLocationCampus(String locationCampus) { this.locationCampus = locationCampus; }
    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
    public Enums.ListingStatus getStatus() { return status; }
    public void setStatus(Enums.ListingStatus status) { this.status = status; }
    public Long getReservedByUserId() { return reservedByUserId; }
    public void setReservedByUserId(Long reservedByUserId) { this.reservedByUserId = reservedByUserId; }
    public Timestamp getReservedUntil() { return reservedUntil; }
    public void setReservedUntil(Timestamp reservedUntil) { this.reservedUntil = reservedUntil; }
    public Long getRelistedFromListingId() { return relistedFromListingId; }
    public void setRelistedFromListingId(Long relistedFromListingId) { this.relistedFromListingId = relistedFromListingId; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public int getViewCount() { return viewCount; }
    public void setViewCount(int viewCount) { this.viewCount = viewCount; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getCategorySlug() { return categorySlug; }
    public void setCategorySlug(String categorySlug) { this.categorySlug = categorySlug; }
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public String getSellerDepartment() { return sellerDepartment; }
    public void setSellerDepartment(String sellerDepartment) { this.sellerDepartment = sellerDepartment; }
    public String getSellerAcademicYear() { return sellerAcademicYear; }
    public void setSellerAcademicYear(String sellerAcademicYear) { this.sellerAcademicYear = sellerAcademicYear; }
    public Enums.AccountStatus getSellerAccountStatus() { return sellerAccountStatus; }
    public void setSellerAccountStatus(Enums.AccountStatus sellerAccountStatus) { this.sellerAccountStatus = sellerAccountStatus; }
    public String getPrimaryImagePath() { return primaryImagePath; }
    public void setPrimaryImagePath(String primaryImagePath) { this.primaryImagePath = primaryImagePath; }
    public List<ListingImage> getImages() { return images; }
    public void setImages(List<ListingImage> images) { this.images = images; }
    public boolean isSavedByCurrentUser() { return savedByCurrentUser; }
    public void setSavedByCurrentUser(boolean savedByCurrentUser) { this.savedByCurrentUser = savedByCurrentUser; }
}

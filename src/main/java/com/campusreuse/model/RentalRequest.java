package com.campusreuse.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class RentalRequest {
    private long id;
    private long listingId;
    private long renterId;
    private long ownerId;
    private Enums.RentalDurationType durationType;
    private int durationCount;
    private Date startDate;
    private Date expectedReturnDate;
    private Date actualReturnDate;
    private BigDecimal agreedRentalPrice;
    private BigDecimal securityDeposit;
    private String message;
    private Enums.RentalRequestStatus status = Enums.RentalRequestStatus.PENDING;
    private String ownerResponse;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined display fields
    private String listingTitle;
    private String listingImagePath;
    private String renterName;
    private String ownerName;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getListingId() { return listingId; }
    public void setListingId(long listingId) { this.listingId = listingId; }
    public long getRenterId() { return renterId; }
    public void setRenterId(long renterId) { this.renterId = renterId; }
    public long getOwnerId() { return ownerId; }
    public void setOwnerId(long ownerId) { this.ownerId = ownerId; }
    public Enums.RentalDurationType getDurationType() { return durationType; }
    public void setDurationType(Enums.RentalDurationType durationType) { this.durationType = durationType; }
    public int getDurationCount() { return durationCount; }
    public void setDurationCount(int durationCount) { this.durationCount = durationCount; }
    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }
    public Date getExpectedReturnDate() { return expectedReturnDate; }
    public void setExpectedReturnDate(Date expectedReturnDate) { this.expectedReturnDate = expectedReturnDate; }
    public Date getActualReturnDate() { return actualReturnDate; }
    public void setActualReturnDate(Date actualReturnDate) { this.actualReturnDate = actualReturnDate; }
    public BigDecimal getAgreedRentalPrice() { return agreedRentalPrice; }
    public void setAgreedRentalPrice(BigDecimal agreedRentalPrice) { this.agreedRentalPrice = agreedRentalPrice; }
    public BigDecimal getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Enums.RentalRequestStatus getStatus() { return status; }
    public void setStatus(Enums.RentalRequestStatus status) { this.status = status; }
    public String getOwnerResponse() { return ownerResponse; }
    public void setOwnerResponse(String ownerResponse) { this.ownerResponse = ownerResponse; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public String getListingTitle() { return listingTitle; }
    public void setListingTitle(String listingTitle) { this.listingTitle = listingTitle; }
    public String getListingImagePath() { return listingImagePath; }
    public void setListingImagePath(String listingImagePath) { this.listingImagePath = listingImagePath; }
    public String getRenterName() { return renterName; }
    public void setRenterName(String renterName) { this.renterName = renterName; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
}

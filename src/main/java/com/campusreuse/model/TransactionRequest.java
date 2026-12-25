package com.campusreuse.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class TransactionRequest {
    private long id;
    private long listingId;
    private long requesterId;
    private long ownerId;
    private Enums.TransactionRequestType requestType;
    private BigDecimal offeredPrice;
    private String message;
    private Enums.TransactionRequestStatus status = Enums.TransactionRequestStatus.PENDING;
    private Timestamp expiresAt;
    private String ownerResponse;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Joined display fields
    private String listingTitle;
    private String listingImagePath;
    private Enums.ListingStatus listingStatus;
    private String requesterName;
    private String ownerName;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getListingId() { return listingId; }
    public void setListingId(long listingId) { this.listingId = listingId; }
    public long getRequesterId() { return requesterId; }
    public void setRequesterId(long requesterId) { this.requesterId = requesterId; }
    public long getOwnerId() { return ownerId; }
    public void setOwnerId(long ownerId) { this.ownerId = ownerId; }
    public Enums.TransactionRequestType getRequestType() { return requestType; }
    public void setRequestType(Enums.TransactionRequestType requestType) { this.requestType = requestType; }
    public BigDecimal getOfferedPrice() { return offeredPrice; }
    public void setOfferedPrice(BigDecimal offeredPrice) { this.offeredPrice = offeredPrice; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Enums.TransactionRequestStatus getStatus() { return status; }
    public void setStatus(Enums.TransactionRequestStatus status) { this.status = status; }
    public Timestamp getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Timestamp expiresAt) { this.expiresAt = expiresAt; }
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
    public Enums.ListingStatus getListingStatus() { return listingStatus; }
    public void setListingStatus(Enums.ListingStatus listingStatus) { this.listingStatus = listingStatus; }
    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
}

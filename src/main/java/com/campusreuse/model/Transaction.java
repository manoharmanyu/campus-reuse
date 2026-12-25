package com.campusreuse.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {
    private long id;
    private long listingId;
    private long sellerId;
    private long buyerId;
    private Enums.ListingType transactionType;
    private Long transactionRequestId;
    private Long rentalRequestId;
    private BigDecimal amount;
    private BigDecimal securityDeposit;
    private Enums.TransactionStatus status;
    private String handoverNotes;
    private Timestamp completedAt;
    private Timestamp createdAt;

    // Joined display fields
    private String listingTitle;
    private String listingImagePath;
    private String sellerName;
    private String buyerName;
    private boolean reviewedByCurrentUser;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getListingId() { return listingId; }
    public void setListingId(long listingId) { this.listingId = listingId; }
    public long getSellerId() { return sellerId; }
    public void setSellerId(long sellerId) { this.sellerId = sellerId; }
    public long getBuyerId() { return buyerId; }
    public void setBuyerId(long buyerId) { this.buyerId = buyerId; }
    public Enums.ListingType getTransactionType() { return transactionType; }
    public void setTransactionType(Enums.ListingType transactionType) { this.transactionType = transactionType; }
    public Long getTransactionRequestId() { return transactionRequestId; }
    public void setTransactionRequestId(Long transactionRequestId) { this.transactionRequestId = transactionRequestId; }
    public Long getRentalRequestId() { return rentalRequestId; }
    public void setRentalRequestId(Long rentalRequestId) { this.rentalRequestId = rentalRequestId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }
    public Enums.TransactionStatus getStatus() { return status; }
    public void setStatus(Enums.TransactionStatus status) { this.status = status; }
    public String getHandoverNotes() { return handoverNotes; }
    public void setHandoverNotes(String handoverNotes) { this.handoverNotes = handoverNotes; }
    public Timestamp getCompletedAt() { return completedAt; }
    public void setCompletedAt(Timestamp completedAt) { this.completedAt = completedAt; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public String getListingTitle() { return listingTitle; }
    public void setListingTitle(String listingTitle) { this.listingTitle = listingTitle; }
    public String getListingImagePath() { return listingImagePath; }
    public void setListingImagePath(String listingImagePath) { this.listingImagePath = listingImagePath; }
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }
    public boolean isReviewedByCurrentUser() { return reviewedByCurrentUser; }
    public void setReviewedByCurrentUser(boolean reviewedByCurrentUser) { this.reviewedByCurrentUser = reviewedByCurrentUser; }
}

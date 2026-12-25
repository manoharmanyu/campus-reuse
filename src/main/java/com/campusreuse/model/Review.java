package com.campusreuse.model;

import java.sql.Timestamp;

public class Review {
    private long id;
    private long transactionId;
    private long reviewerId;
    private long revieweeId;
    private long listingId;
    private int rating;
    private String comment;
    private Timestamp createdAt;

    private String reviewerName;
    private String listingTitle;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTransactionId() { return transactionId; }
    public void setTransactionId(long transactionId) { this.transactionId = transactionId; }
    public long getReviewerId() { return reviewerId; }
    public void setReviewerId(long reviewerId) { this.reviewerId = reviewerId; }
    public long getRevieweeId() { return revieweeId; }
    public void setRevieweeId(long revieweeId) { this.revieweeId = revieweeId; }
    public long getListingId() { return listingId; }
    public void setListingId(long listingId) { this.listingId = listingId; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }
    public String getListingTitle() { return listingTitle; }
    public void setListingTitle(String listingTitle) { this.listingTitle = listingTitle; }
}

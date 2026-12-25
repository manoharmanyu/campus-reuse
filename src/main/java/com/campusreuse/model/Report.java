package com.campusreuse.model;

import java.sql.Timestamp;

public class Report {
    private long id;
    private long reporterId;
    private Long reportedListingId;
    private Long reportedUserId;
    private String reason;
    private String details;
    private Enums.ReportStatus status = Enums.ReportStatus.OPEN;
    private Long reviewedByAdminId;
    private String resolutionNotes;
    private Timestamp createdAt;

    private String reporterName;
    private String reportedListingTitle;
    private String reportedUserName;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getReporterId() { return reporterId; }
    public void setReporterId(long reporterId) { this.reporterId = reporterId; }
    public Long getReportedListingId() { return reportedListingId; }
    public void setReportedListingId(Long reportedListingId) { this.reportedListingId = reportedListingId; }
    public Long getReportedUserId() { return reportedUserId; }
    public void setReportedUserId(Long reportedUserId) { this.reportedUserId = reportedUserId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public Enums.ReportStatus getStatus() { return status; }
    public void setStatus(Enums.ReportStatus status) { this.status = status; }
    public Long getReviewedByAdminId() { return reviewedByAdminId; }
    public void setReviewedByAdminId(Long reviewedByAdminId) { this.reviewedByAdminId = reviewedByAdminId; }
    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }
    public String getReportedListingTitle() { return reportedListingTitle; }
    public void setReportedListingTitle(String reportedListingTitle) { this.reportedListingTitle = reportedListingTitle; }
    public String getReportedUserName() { return reportedUserName; }
    public void setReportedUserName(String reportedUserName) { this.reportedUserName = reportedUserName; }
}

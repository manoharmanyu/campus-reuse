package com.campusreuse.model;

import java.sql.Timestamp;

public class DataDeletionRequest {
    private long id;
    private long userId;
    private String reason;
    private String status; // PENDING, COMPLETED, CANCELLED
    private Long processedByAdminId;
    private String adminNotes;
    private Timestamp requestedAt;
    private Timestamp processedAt;

    private String studentName;
    private String studentEmail;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getProcessedByAdminId() { return processedByAdminId; }
    public void setProcessedByAdminId(Long processedByAdminId) { this.processedByAdminId = processedByAdminId; }
    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }
    public Timestamp getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Timestamp requestedAt) { this.requestedAt = requestedAt; }
    public Timestamp getProcessedAt() { return processedAt; }
    public void setProcessedAt(Timestamp processedAt) { this.processedAt = processedAt; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
}

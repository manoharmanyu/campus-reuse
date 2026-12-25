package com.campusreuse.model;

import java.sql.Timestamp;

public class StudentVerification {
    private long id;
    private long userId;
    private String documentFilename;
    private String documentMimeType;
    private Long documentSizeBytes;
    private String documentSha256;
    private Enums.VerificationStatus status = Enums.VerificationStatus.PENDING;
    private Long reviewerAdminId;
    private String reviewNotes;
    private Timestamp submittedAt;
    private Timestamp reviewedAt;
    private Timestamp documentDeletedAt;

    // Joined display fields for admin review
    private String studentName;
    private String studentCollegeEmail;
    private String studentCollegeName;
    private String studentDepartment;
    private String studentCourseDegree;
    private String studentAcademicYear;
    private String studentRollNumber;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getDocumentFilename() { return documentFilename; }
    public void setDocumentFilename(String documentFilename) { this.documentFilename = documentFilename; }
    public String getDocumentMimeType() { return documentMimeType; }
    public void setDocumentMimeType(String documentMimeType) { this.documentMimeType = documentMimeType; }
    public Long getDocumentSizeBytes() { return documentSizeBytes; }
    public void setDocumentSizeBytes(Long documentSizeBytes) { this.documentSizeBytes = documentSizeBytes; }
    public String getDocumentSha256() { return documentSha256; }
    public void setDocumentSha256(String documentSha256) { this.documentSha256 = documentSha256; }
    public Enums.VerificationStatus getStatus() { return status; }
    public void setStatus(Enums.VerificationStatus status) { this.status = status; }
    public Long getReviewerAdminId() { return reviewerAdminId; }
    public void setReviewerAdminId(Long reviewerAdminId) { this.reviewerAdminId = reviewerAdminId; }
    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
    public Timestamp getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Timestamp submittedAt) { this.submittedAt = submittedAt; }
    public Timestamp getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Timestamp reviewedAt) { this.reviewedAt = reviewedAt; }
    public Timestamp getDocumentDeletedAt() { return documentDeletedAt; }
    public void setDocumentDeletedAt(Timestamp documentDeletedAt) { this.documentDeletedAt = documentDeletedAt; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStudentCollegeEmail() { return studentCollegeEmail; }
    public void setStudentCollegeEmail(String studentCollegeEmail) { this.studentCollegeEmail = studentCollegeEmail; }
    public String getStudentCollegeName() { return studentCollegeName; }
    public void setStudentCollegeName(String studentCollegeName) { this.studentCollegeName = studentCollegeName; }
    public String getStudentDepartment() { return studentDepartment; }
    public void setStudentDepartment(String studentDepartment) { this.studentDepartment = studentDepartment; }
    public String getStudentCourseDegree() { return studentCourseDegree; }
    public void setStudentCourseDegree(String studentCourseDegree) { this.studentCourseDegree = studentCourseDegree; }
    public String getStudentAcademicYear() { return studentAcademicYear; }
    public void setStudentAcademicYear(String studentAcademicYear) { this.studentAcademicYear = studentAcademicYear; }
    public String getStudentRollNumber() { return studentRollNumber; }
    public void setStudentRollNumber(String studentRollNumber) { this.studentRollNumber = studentRollNumber; }
}

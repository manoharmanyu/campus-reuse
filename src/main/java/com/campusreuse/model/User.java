package com.campusreuse.model;

import java.sql.Timestamp;

public class User {
    private long id;
    private String fullName;
    private String username;
    private String collegeEmail;
    private String personalEmail;
    private String mobileNumber;
    private String collegeName;
    private String department;
    private String courseDegree;
    private String academicYear;
    private String studentRollNumber;
    private String passwordHash;
    private String googleId;
    private Enums.Role role = Enums.Role.STUDENT;
    private Enums.AccountStatus accountStatus = Enums.AccountStatus.PENDING_VERIFICATION;
    private int failedLoginAttempts;
    private Timestamp lockedUntil;
    private boolean demo;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Optional joined profile fields
    private UserProfile profile;

    public boolean isVerified() {
        return accountStatus == Enums.AccountStatus.VERIFIED;
    }

    public boolean isAdmin() {
        return role == Enums.Role.ADMIN;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getCollegeEmail() { return collegeEmail; }
    public void setCollegeEmail(String collegeEmail) { this.collegeEmail = collegeEmail; }
    public String getPersonalEmail() { return personalEmail; }
    public void setPersonalEmail(String personalEmail) { this.personalEmail = personalEmail; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getCourseDegree() { return courseDegree; }
    public void setCourseDegree(String courseDegree) { this.courseDegree = courseDegree; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public String getStudentRollNumber() { return studentRollNumber; }
    public void setStudentRollNumber(String studentRollNumber) { this.studentRollNumber = studentRollNumber; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getGoogleId() { return googleId; }
    public void setGoogleId(String googleId) { this.googleId = googleId; }
    public Enums.Role getRole() { return role; }
    public void setRole(Enums.Role role) { this.role = role; }
    public Enums.AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(Enums.AccountStatus accountStatus) { this.accountStatus = accountStatus; }
    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public void setFailedLoginAttempts(int failedLoginAttempts) { this.failedLoginAttempts = failedLoginAttempts; }
    public Timestamp getLockedUntil() { return lockedUntil; }
    public void setLockedUntil(Timestamp lockedUntil) { this.lockedUntil = lockedUntil; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public UserProfile getProfile() { return profile; }
    public void setProfile(UserProfile profile) { this.profile = profile; }
}

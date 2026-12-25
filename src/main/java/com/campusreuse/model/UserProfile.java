package com.campusreuse.model;

import java.sql.Timestamp;

public class UserProfile {
    private long userId;
    private String profilePicturePath;
    private String bio;
    private String campusLocation;
    private boolean showPhoneToVerified;
    private boolean showEmailToVerified;
    private Enums.ContactMethod preferredContactMethod = Enums.ContactMethod.IN_APP;
    private boolean emailNotificationsOptIn;
    private String emailUnsubscribeToken;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getProfilePicturePath() { return profilePicturePath; }
    public void setProfilePicturePath(String profilePicturePath) { this.profilePicturePath = profilePicturePath; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getCampusLocation() { return campusLocation; }
    public void setCampusLocation(String campusLocation) { this.campusLocation = campusLocation; }
    public boolean isShowPhoneToVerified() { return showPhoneToVerified; }
    public void setShowPhoneToVerified(boolean showPhoneToVerified) { this.showPhoneToVerified = showPhoneToVerified; }
    public boolean isShowEmailToVerified() { return showEmailToVerified; }
    public void setShowEmailToVerified(boolean showEmailToVerified) { this.showEmailToVerified = showEmailToVerified; }
    public Enums.ContactMethod getPreferredContactMethod() { return preferredContactMethod; }
    public void setPreferredContactMethod(Enums.ContactMethod preferredContactMethod) { this.preferredContactMethod = preferredContactMethod; }
    public boolean isEmailNotificationsOptIn() { return emailNotificationsOptIn; }
    public void setEmailNotificationsOptIn(boolean emailNotificationsOptIn) { this.emailNotificationsOptIn = emailNotificationsOptIn; }
    public String getEmailUnsubscribeToken() { return emailUnsubscribeToken; }
    public void setEmailUnsubscribeToken(String emailUnsubscribeToken) { this.emailUnsubscribeToken = emailUnsubscribeToken; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}

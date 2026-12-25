package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Enums;
import com.campusreuse.model.UserProfile;

import com.campusreuse.util.PasswordUtil;

import java.sql.*;
import java.util.Optional;

public class UserProfileDAO {

    public void createDefault(Connection conn, long userId) throws SQLException {
        String sql = "INSERT INTO user_profiles (user_id, show_phone_to_verified, show_email_to_verified, preferred_contact_method, email_notifications_opt_in, email_unsubscribe_token) VALUES (?, FALSE, FALSE, 'IN_APP', FALSE, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, PasswordUtil.generateSecureToken(24));
            ps.executeUpdate();
        }
    }

    public Optional<UserProfile> findByUserId(long userId) throws SQLException {
        String sql = "SELECT * FROM user_profiles WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserProfile p = new UserProfile();
                    p.setUserId(rs.getLong("user_id"));
                    p.setProfilePicturePath(rs.getString("profile_picture_path"));
                    p.setBio(rs.getString("bio"));
                    p.setCampusLocation(rs.getString("campus_location"));
                    p.setShowPhoneToVerified(rs.getBoolean("show_phone_to_verified"));
                    p.setShowEmailToVerified(rs.getBoolean("show_email_to_verified"));
                    p.setPreferredContactMethod(Enums.ContactMethod.valueOf(rs.getString("preferred_contact_method")));
                    p.setEmailNotificationsOptIn(rs.getBoolean("email_notifications_opt_in"));
                    p.setEmailUnsubscribeToken(rs.getString("email_unsubscribe_token"));
                    p.setCreatedAt(rs.getTimestamp("created_at"));
                    p.setUpdatedAt(rs.getTimestamp("updated_at"));
                    return Optional.of(p);
                }
            }
        }
        return Optional.empty();
    }

    public void upsert(Connection conn, UserProfile profile) throws SQLException {
        String checkSql = "SELECT 1 FROM user_profiles WHERE user_id = ?";
        boolean exists;
        try (PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setLong(1, profile.getUserId());
            try (ResultSet rs = check.executeQuery()) {
                exists = rs.next();
            }
        }
        if (exists) {
            String updateSql = """
                    UPDATE user_profiles
                    SET profile_picture_path = COALESCE(?, profile_picture_path),
                        bio = ?, campus_location = ?,
                        show_phone_to_verified = ?, show_email_to_verified = ?,
                        preferred_contact_method = ?,
                        email_notifications_opt_in = ?
                    WHERE user_id = ?
                    """;
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, profile.getProfilePicturePath());
                ps.setString(2, profile.getBio());
                ps.setString(3, profile.getCampusLocation());
                ps.setBoolean(4, profile.isShowPhoneToVerified());
                ps.setBoolean(5, profile.isShowEmailToVerified());
                ps.setString(6, profile.getPreferredContactMethod().name());
                ps.setBoolean(7, profile.isEmailNotificationsOptIn());
                ps.setLong(8, profile.getUserId());
                ps.executeUpdate();
            }
        } else {
            String insertSql = """
                    INSERT INTO user_profiles (
                        user_id, profile_picture_path, bio, campus_location,
                        show_phone_to_verified, show_email_to_verified, preferred_contact_method,
                        email_notifications_opt_in, email_unsubscribe_token
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setLong(1, profile.getUserId());
                ps.setString(2, profile.getProfilePicturePath());
                ps.setString(3, profile.getBio());
                ps.setString(4, profile.getCampusLocation());
                ps.setBoolean(5, profile.isShowPhoneToVerified());
                ps.setBoolean(6, profile.isShowEmailToVerified());
                ps.setString(7, profile.getPreferredContactMethod().name());
                ps.setBoolean(8, profile.isEmailNotificationsOptIn());
                ps.setString(9, PasswordUtil.generateSecureToken(24));
                ps.executeUpdate();
            }
        }
    }

    /**
     * One-click email unsubscribe by token (no login required, zero dark patterns).
     */
    public boolean unsubscribeByToken(String token) throws SQLException {
        String sql = "UPDATE user_profiles SET email_notifications_opt_in = FALSE WHERE email_unsubscribe_token = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            return ps.executeUpdate() == 1;
        }
    }
}

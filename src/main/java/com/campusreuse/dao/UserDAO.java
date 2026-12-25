package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Enums;
import com.campusreuse.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    public long create(Connection conn, User user) throws SQLException {
        String sql = """
                INSERT INTO users (
                    full_name, username, college_email, personal_email, mobile_number,
                    college_name, department, course_degree, academic_year,
                    student_roll_number, password_hash, google_id, role, account_status, is_demo
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName());
            if (user.getUsername() != null && !user.getUsername().isBlank()) ps.setString(2, user.getUsername().trim());
            else ps.setNull(2, Types.VARCHAR);
            ps.setString(3, user.getCollegeEmail().toLowerCase());
            if (user.getPersonalEmail() != null && !user.getPersonalEmail().isBlank()) {
                ps.setString(4, user.getPersonalEmail().toLowerCase());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setString(5, user.getMobileNumber());
            ps.setString(6, user.getCollegeName());
            ps.setString(7, user.getDepartment());
            ps.setString(8, user.getCourseDegree());
            ps.setString(9, user.getAcademicYear());
            ps.setString(10, user.getStudentRollNumber());
            ps.setString(11, user.getPasswordHash());
            if (user.getGoogleId() != null && !user.getGoogleId().isBlank()) ps.setString(12, user.getGoogleId());
            else ps.setNull(12, Types.VARCHAR);
            ps.setString(13, user.getRole().name());
            ps.setString(14, user.getAccountStatus().name());
            ps.setBoolean(15, user.isDemo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    user.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to obtain generated user ID");
    }

    public Optional<User> findById(long id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return findById(conn, id);
        }
    }

    public Optional<User> findById(Connection conn, long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> findByCollegeEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE LOWER(college_email) = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> findByEmailOrUsername(String identifier) throws SQLException {
        String sql = "SELECT * FROM users WHERE LOWER(college_email) = ? OR LOWER(username) = ? LIMIT 1";
        String normalized = identifier.trim().toLowerCase();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, normalized);
            ps.setString(2, normalized);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> findByGoogleId(String googleId) throws SQLException {
        String sql = "SELECT * FROM users WHERE google_id = ? LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, googleId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public void linkGoogleId(long userId, String googleId) throws SQLException {
        String sql = "UPDATE users SET google_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, googleId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    public boolean existsByCollegeEmailOrRoll(Connection conn, String email, String collegeName, String rollNumber) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE college_email = ? OR (college_name = ? AND student_roll_number = ?) LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, collegeName.trim());
            ps.setString(3, rollNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void updateLoginFailure(long userId, int attempts, Timestamp lockedUntil) throws SQLException {
        String sql = "UPDATE users SET failed_login_attempts = ?, locked_until = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attempts);
            if (lockedUntil != null) {
                ps.setTimestamp(2, lockedUntil);
            } else {
                ps.setNull(2, Types.TIMESTAMP);
            }
            ps.setLong(3, userId);
            ps.executeUpdate();
        }
    }

    public void resetLoginFailures(long userId) throws SQLException {
        updateLoginFailure(userId, 0, null);
    }

    public void updatePasswordHash(Connection conn, long userId, String newHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ?, failed_login_attempts = 0, locked_until = NULL WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    public void updateAccountStatus(Connection conn, long userId, Enums.AccountStatus status) throws SQLException {
        String sql = "UPDATE users SET account_status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Updates permitted student profile details ONLY.
     * Deliberately excludes role, account_status, college_email, and student_roll_number
     * so a student can never elevate privileges or alter verification status.
     */
    public void updatePermittedStudentFields(Connection conn, long userId, String fullName,
                                             String personalEmail, String mobileNumber,
                                             String department, String courseDegree,
                                             String academicYear) throws SQLException {
        String sql = """
                UPDATE users
                SET full_name = ?, personal_email = ?, mobile_number = ?,
                    department = ?, course_degree = ?, academic_year = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            if (personalEmail != null && !personalEmail.isBlank()) {
                ps.setString(2, personalEmail.toLowerCase());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setString(3, mobileNumber);
            ps.setString(4, department);
            ps.setString(5, courseDegree);
            ps.setString(6, academicYear);
            ps.setLong(7, userId);
            ps.executeUpdate();
        }
    }

    public List<User> findAllStudents(int limit, int offset) throws SQLException {
        String sql = "SELECT * FROM users WHERE role = 'STUDENT' ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<String> findDistinctColleges() throws SQLException {
        String sql = "SELECT DISTINCT college_name FROM users WHERE role = 'STUDENT' ORDER BY college_name ASC";
        List<String> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    public int countByStatus(Enums.AccountStatus status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'STUDENT' AND account_status = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countAllStudents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'STUDENT'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setFullName(rs.getString("full_name"));
        u.setUsername(rs.getString("username"));
        u.setCollegeEmail(rs.getString("college_email"));
        u.setPersonalEmail(rs.getString("personal_email"));
        u.setMobileNumber(rs.getString("mobile_number"));
        u.setCollegeName(rs.getString("college_name"));
        u.setDepartment(rs.getString("department"));
        u.setCourseDegree(rs.getString("course_degree"));
        u.setAcademicYear(rs.getString("academic_year"));
        u.setStudentRollNumber(rs.getString("student_roll_number"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setGoogleId(rs.getString("google_id"));
        u.setRole(Enums.Role.valueOf(rs.getString("role")));
        u.setAccountStatus(Enums.AccountStatus.valueOf(rs.getString("account_status")));
        u.setFailedLoginAttempts(rs.getInt("failed_login_attempts"));
        u.setLockedUntil(rs.getTimestamp("locked_until"));
        u.setDemo(rs.getBoolean("is_demo"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        u.setUpdatedAt(rs.getTimestamp("updated_at"));
        return u;
    }
}

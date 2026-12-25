package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Enums;
import com.campusreuse.model.StudentVerification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentVerificationDAO {

    public long create(Connection conn, StudentVerification v) throws SQLException {
        String sql = """
                INSERT INTO student_verifications (
                    user_id, document_filename, document_mime_type, document_size_bytes,
                    document_sha256, status
                ) VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, v.getUserId());
            ps.setString(2, v.getDocumentFilename());
            ps.setString(3, v.getDocumentMimeType());
            if (v.getDocumentSizeBytes() != null) {
                ps.setLong(4, v.getDocumentSizeBytes());
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            ps.setString(5, v.getDocumentSha256());
            ps.setString(6, v.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    v.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to create verification record");
    }

    public Optional<StudentVerification> findById(long id) throws SQLException {
        String sql = """
                SELECT sv.*, u.full_name, u.college_email, u.college_name,
                       u.department, u.course_degree, u.academic_year, u.student_roll_number
                FROM student_verifications sv
                JOIN users u ON u.id = sv.user_id
                WHERE sv.id = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<StudentVerification> findLatestByUserId(long userId) throws SQLException {
        String sql = """
                SELECT sv.*, u.full_name, u.college_email, u.college_name,
                       u.department, u.course_degree, u.academic_year, u.student_roll_number
                FROM student_verifications sv
                JOIN users u ON u.id = sv.user_id
                WHERE sv.user_id = ?
                ORDER BY sv.submitted_at DESC, sv.id DESC
                LIMIT 1
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<StudentVerification> findByStatus(Enums.VerificationStatus status) throws SQLException {
        String sql = """
                SELECT sv.*, u.full_name, u.college_email, u.college_name,
                       u.department, u.course_degree, u.academic_year, u.student_roll_number
                FROM student_verifications sv
                JOIN users u ON u.id = sv.user_id
                WHERE sv.status = ?
                ORDER BY sv.submitted_at ASC
                """;
        List<StudentVerification> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void updateReviewDecision(Connection conn, long verificationId, Enums.VerificationStatus newStatus,
                                     long reviewerAdminId, String notes) throws SQLException {
        String sql = """
                UPDATE student_verifications
                SET status = ?, reviewer_admin_id = ?, review_notes = ?, reviewed_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.name());
            ps.setLong(2, reviewerAdminId);
            ps.setString(3, notes);
            ps.setLong(4, verificationId);
            ps.executeUpdate();
        }
    }

    public List<StudentVerification> findDocumentsEligibleForRetentionPurge(int retentionDays) throws SQLException {
        String sql = """
                SELECT sv.*, u.full_name, u.college_email, u.college_name,
                       u.department, u.course_degree, u.academic_year, u.student_roll_number
                FROM student_verifications sv
                JOIN users u ON u.id = sv.user_id
                WHERE sv.status IN ('APPROVED', 'REJECTED')
                  AND sv.document_filename IS NOT NULL
                  AND sv.document_deleted_at IS NULL
                  AND sv.reviewed_at IS NOT NULL
                  AND sv.reviewed_at < ?
                """;
        Timestamp cutoff = new Timestamp(System.currentTimeMillis() - (retentionDays * 86400_000L));
        List<StudentVerification> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, cutoff);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void markDocumentPurged(Connection conn, long verificationId) throws SQLException {
        String sql = """
                UPDATE student_verifications
                SET document_filename = NULL,
                    document_mime_type = NULL,
                    document_size_bytes = NULL,
                    document_deleted_at = CURRENT_TIMESTAMP,
                    status = CASE WHEN status = 'PENDING' THEN 'PURGED' ELSE status END
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, verificationId);
            ps.executeUpdate();
        }
    }

    private StudentVerification mapRow(ResultSet rs) throws SQLException {
        StudentVerification v = new StudentVerification();
        v.setId(rs.getLong("id"));
        v.setUserId(rs.getLong("user_id"));
        v.setDocumentFilename(rs.getString("document_filename"));
        v.setDocumentMimeType(rs.getString("document_mime_type"));
        long size = rs.getLong("document_size_bytes");
        v.setDocumentSizeBytes(rs.wasNull() ? null : size);
        v.setDocumentSha256(rs.getString("document_sha256"));
        v.setStatus(Enums.VerificationStatus.valueOf(rs.getString("status")));
        long revId = rs.getLong("reviewer_admin_id");
        v.setReviewerAdminId(rs.wasNull() ? null : revId);
        v.setReviewNotes(rs.getString("review_notes"));
        v.setSubmittedAt(rs.getTimestamp("submitted_at"));
        v.setReviewedAt(rs.getTimestamp("reviewed_at"));
        v.setDocumentDeletedAt(rs.getTimestamp("document_deleted_at"));
        v.setStudentName(rs.getString("full_name"));
        v.setStudentCollegeEmail(rs.getString("college_email"));
        v.setStudentCollegeName(rs.getString("college_name"));
        v.setStudentDepartment(rs.getString("department"));
        v.setStudentCourseDegree(rs.getString("course_degree"));
        v.setStudentAcademicYear(rs.getString("academic_year"));
        v.setStudentRollNumber(rs.getString("student_roll_number"));
        return v;
    }
}

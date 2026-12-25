package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.DataDeletionRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DataDeletionRequestDAO {

    public long create(Connection conn, long userId, String reason) throws SQLException {
        String sql = "INSERT INTO data_deletion_requests (user_id, reason, status) VALUES (?, ?, 'PENDING')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, userId);
            ps.setString(2, reason);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Failed to create data deletion request");
    }

    public boolean hasPendingForUser(long userId) throws SQLException {
        String sql = "SELECT 1 FROM data_deletion_requests WHERE user_id = ? AND status = 'PENDING' LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Optional<DataDeletionRequest> findById(long id) throws SQLException {
        String sql = """
                SELECT d.*, u.full_name, u.college_email
                FROM data_deletion_requests d
                JOIN users u ON u.id = d.user_id
                WHERE d.id = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<DataDeletionRequest> findAll() throws SQLException {
        String sql = """
                SELECT d.*, u.full_name, u.college_email
                FROM data_deletion_requests d
                JOIN users u ON u.id = d.user_id
                ORDER BY CASE d.status WHEN 'PENDING' THEN 1 ELSE 2 END, d.requested_at DESC
                """;
        List<DataDeletionRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public void markProcessed(Connection conn, long requestId, String status, long adminId, String notes) throws SQLException {
        String sql = "UPDATE data_deletion_requests SET status = ?, processed_by_admin_id = ?, admin_notes = ?, processed_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, adminId);
            ps.setString(3, notes);
            ps.setLong(4, requestId);
            ps.executeUpdate();
        }
    }

    private DataDeletionRequest mapRow(ResultSet rs) throws SQLException {
        DataDeletionRequest d = new DataDeletionRequest();
        d.setId(rs.getLong("id"));
        d.setUserId(rs.getLong("user_id"));
        d.setReason(rs.getString("reason"));
        d.setStatus(rs.getString("status"));
        long aid = rs.getLong("processed_by_admin_id");
        d.setProcessedByAdminId(rs.wasNull() ? null : aid);
        d.setAdminNotes(rs.getString("admin_notes"));
        d.setRequestedAt(rs.getTimestamp("requested_at"));
        d.setProcessedAt(rs.getTimestamp("processed_at"));
        d.setStudentName(rs.getString("full_name"));
        d.setStudentEmail(rs.getString("college_email"));
        return d;
    }
}

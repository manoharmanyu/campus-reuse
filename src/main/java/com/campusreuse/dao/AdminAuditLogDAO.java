package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.AdminAuditLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminAuditLogDAO {

    public void log(Connection conn, long adminId, String action, String targetType,
                    Long targetId, String details, String ipAddress) throws SQLException {
        String sql = "INSERT INTO admin_audit_logs (admin_id, action, target_type, target_id, details, ip_address) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, adminId);
            ps.setString(2, action);
            ps.setString(3, targetType);
            if (targetId != null) ps.setLong(4, targetId);
            else ps.setNull(4, Types.BIGINT);
            ps.setString(5, details);
            ps.setString(6, ipAddress);
            ps.executeUpdate();
        }
    }

    public void logStandalone(long adminId, String action, String targetType,
                              Long targetId, String details, String ipAddress) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            log(conn, adminId, action, targetType, targetId, details, ipAddress);
        }
    }

    public List<AdminAuditLog> findRecent(int limit) throws SQLException {
        String sql = """
                SELECT a.*, u.full_name AS admin_name
                FROM admin_audit_logs a
                JOIN users u ON u.id = a.admin_id
                ORDER BY a.created_at DESC, a.id DESC
                LIMIT ?
                """;
        List<AdminAuditLog> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AdminAuditLog l = new AdminAuditLog();
                    l.setId(rs.getLong("id"));
                    l.setAdminId(rs.getLong("admin_id"));
                    l.setAdminName(rs.getString("admin_name"));
                    l.setAction(rs.getString("action"));
                    l.setTargetType(rs.getString("target_type"));
                    long tid = rs.getLong("target_id");
                    l.setTargetId(rs.wasNull() ? null : tid);
                    l.setDetails(rs.getString("details"));
                    l.setIpAddress(rs.getString("ip_address"));
                    l.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(l);
                }
            }
        }
        return list;
    }
}

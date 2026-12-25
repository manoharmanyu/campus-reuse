package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Report;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public void create(Report report) throws SQLException {
        String sql = "INSERT INTO reports (reporter_id, reported_listing_id, reported_user_id, reason, details, status) VALUES (?, ?, ?, ?, ?, 'OPEN')";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, report.getReporterId());
            if (report.getReportedListingId() != null) ps.setLong(2, report.getReportedListingId());
            else ps.setNull(2, Types.BIGINT);
            if (report.getReportedUserId() != null) ps.setLong(3, report.getReportedUserId());
            else ps.setNull(3, Types.BIGINT);
            ps.setString(4, report.getReason());
            ps.setString(5, report.getDetails());
            ps.executeUpdate();
        }
    }

    public List<Report> findAll() throws SQLException {
        String sql = """
                SELECT r.*,
                       rep.full_name AS reporter_name,
                       l.title AS listing_title,
                       ru.full_name AS reported_user_name
                FROM reports r
                JOIN users rep ON rep.id = r.reporter_id
                LEFT JOIN listings l ON l.id = r.reported_listing_id
                LEFT JOIN users ru ON ru.id = r.reported_user_id
                ORDER BY CASE r.status
                    WHEN 'OPEN' THEN 1
                    WHEN 'UNDER_REVIEW' THEN 2
                    WHEN 'RESOLVED' THEN 3
                    ELSE 4 END, r.created_at DESC
                """;
        List<Report> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Report r = new Report();
                r.setId(rs.getLong("id"));
                r.setReporterId(rs.getLong("reporter_id"));
                long lid = rs.getLong("reported_listing_id");
                r.setReportedListingId(rs.wasNull() ? null : lid);
                long uid = rs.getLong("reported_user_id");
                r.setReportedUserId(rs.wasNull() ? null : uid);
                r.setReason(rs.getString("reason"));
                r.setDetails(rs.getString("details"));
                r.setStatus(Enums.ReportStatus.valueOf(rs.getString("status")));
                r.setResolutionNotes(rs.getString("resolution_notes"));
                r.setCreatedAt(rs.getTimestamp("created_at"));
                r.setReporterName(rs.getString("reporter_name"));
                r.setReportedListingTitle(rs.getString("listing_title"));
                r.setReportedUserName(rs.getString("reported_user_name"));
                list.add(r);
            }
        }
        return list;
    }

    public void resolve(Connection conn, long reportId, Enums.ReportStatus status, long adminId, String notes) throws SQLException {
        String sql = "UPDATE reports SET status = ?, reviewed_by_admin_id = ?, resolution_notes = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, adminId);
            ps.setString(3, notes);
            ps.setLong(4, reportId);
            ps.executeUpdate();
        }
    }

    public int countOpen() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reports WHERE status IN ('OPEN', 'UNDER_REVIEW')";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}

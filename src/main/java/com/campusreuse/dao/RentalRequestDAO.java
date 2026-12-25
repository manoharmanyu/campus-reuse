package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Enums;
import com.campusreuse.model.RentalRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RentalRequestDAO {

    private static final String BASE_SELECT = """
            SELECT rr.*,
                   l.title AS listing_title,
                   (SELECT li.image_path FROM listing_images li
                    WHERE li.listing_id = l.id
                    ORDER BY li.is_primary DESC, li.display_order ASC, li.id ASC
                    LIMIT 1) AS listing_image_path,
                   ren.full_name AS renter_name,
                   own.full_name AS owner_name
            FROM rental_requests rr
            JOIN listings l ON l.id = rr.listing_id
            JOIN users ren ON ren.id = rr.renter_id
            JOIN users own ON own.id = rr.owner_id
            """;

    public long create(Connection conn, RentalRequest rr) throws SQLException {
        String sql = """
                INSERT INTO rental_requests (
                    listing_id, renter_id, owner_id, duration_type, duration_count,
                    start_date, expected_return_date, agreed_rental_price, security_deposit,
                    message, status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, rr.getListingId());
            ps.setLong(2, rr.getRenterId());
            ps.setLong(3, rr.getOwnerId());
            ps.setString(4, rr.getDurationType().name());
            ps.setInt(5, rr.getDurationCount());
            ps.setDate(6, rr.getStartDate());
            ps.setDate(7, rr.getExpectedReturnDate());
            ps.setBigDecimal(8, rr.getAgreedRentalPrice());
            ps.setBigDecimal(9, rr.getSecurityDeposit());
            ps.setString(10, rr.getMessage());
            ps.setString(11, rr.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    rr.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to create rental request");
    }

    public Optional<RentalRequest> findByIdForUpdate(Connection conn, long id) throws SQLException {
        String sql = "SELECT * FROM rental_requests WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapBareRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public boolean hasActiveRentalForListing(Connection conn, long listingId) throws SQLException {
        String sql = "SELECT 1 FROM rental_requests WHERE listing_id = ? AND status IN ('APPROVED', 'ACTIVE') LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, listingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean hasPendingRequestFromRenter(Connection conn, long listingId, long renterId) throws SQLException {
        String sql = "SELECT 1 FROM rental_requests WHERE listing_id = ? AND renter_id = ? AND status IN ('PENDING','APPROVED','ACTIVE') LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, listingId);
            ps.setLong(2, renterId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void updateStatus(Connection conn, long id, Enums.RentalRequestStatus status,
                             String ownerResponse, Date actualReturnDate) throws SQLException {
        String sql = "UPDATE rental_requests SET status = ?, owner_response = ?, actual_return_date = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, ownerResponse);
            if (actualReturnDate != null) {
                ps.setDate(3, actualReturnDate);
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setLong(4, id);
            ps.executeUpdate();
        }
    }

    public void rejectOtherPendingForListing(Connection conn, long listingId, long approvedRequestId, String reason) throws SQLException {
        String sql = "UPDATE rental_requests SET status = 'REJECTED', owner_response = ? WHERE listing_id = ? AND id != ? AND status = 'PENDING'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reason);
            ps.setLong(2, listingId);
            ps.setLong(3, approvedRequestId);
            ps.executeUpdate();
        }
    }

    public List<RentalRequest> findIncomingForOwner(long ownerId) throws SQLException {
        return queryList(BASE_SELECT + " WHERE rr.owner_id = ? ORDER BY rr.created_at DESC", ownerId);
    }

    public List<RentalRequest> findOutgoingForRenter(long renterId) throws SQLException {
        return queryList(BASE_SELECT + " WHERE rr.renter_id = ? ORDER BY rr.created_at DESC", renterId);
    }

    private List<RentalRequest> queryList(String sql, long userId) throws SQLException {
        List<RentalRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapJoinedRow(rs));
                }
            }
        }
        return list;
    }

    private RentalRequest mapBareRow(ResultSet rs) throws SQLException {
        RentalRequest rr = new RentalRequest();
        rr.setId(rs.getLong("id"));
        rr.setListingId(rs.getLong("listing_id"));
        rr.setRenterId(rs.getLong("renter_id"));
        rr.setOwnerId(rs.getLong("owner_id"));
        rr.setDurationType(Enums.RentalDurationType.valueOf(rs.getString("duration_type")));
        rr.setDurationCount(rs.getInt("duration_count"));
        rr.setStartDate(rs.getDate("start_date"));
        rr.setExpectedReturnDate(rs.getDate("expected_return_date"));
        rr.setActualReturnDate(rs.getDate("actual_return_date"));
        rr.setAgreedRentalPrice(rs.getBigDecimal("agreed_rental_price"));
        rr.setSecurityDeposit(rs.getBigDecimal("security_deposit"));
        rr.setMessage(rs.getString("message"));
        rr.setStatus(Enums.RentalRequestStatus.valueOf(rs.getString("status")));
        rr.setOwnerResponse(rs.getString("owner_response"));
        rr.setCreatedAt(rs.getTimestamp("created_at"));
        rr.setUpdatedAt(rs.getTimestamp("updated_at"));
        return rr;
    }

    private RentalRequest mapJoinedRow(ResultSet rs) throws SQLException {
        RentalRequest rr = mapBareRow(rs);
        rr.setListingTitle(rs.getString("listing_title"));
        rr.setListingImagePath(rs.getString("listing_image_path"));
        rr.setRenterName(rs.getString("renter_name"));
        rr.setOwnerName(rs.getString("owner_name"));
        return rr;
    }
}

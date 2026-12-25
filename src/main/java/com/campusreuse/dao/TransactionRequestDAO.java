package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Enums;
import com.campusreuse.model.TransactionRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionRequestDAO {

    private static final String BASE_SELECT = """
            SELECT tr.*,
                   l.title AS listing_title, l.status AS listing_status,
                   (SELECT li.image_path FROM listing_images li
                    WHERE li.listing_id = l.id
                    ORDER BY li.is_primary DESC, li.display_order ASC, li.id ASC
                    LIMIT 1) AS listing_image_path,
                   req.full_name AS requester_name,
                   own.full_name AS owner_name
            FROM transaction_requests tr
            JOIN listings l ON l.id = tr.listing_id
            JOIN users req ON req.id = tr.requester_id
            JOIN users own ON own.id = tr.owner_id
            """;

    public long create(Connection conn, TransactionRequest tr) throws SQLException {
        String sql = """
                INSERT INTO transaction_requests (
                    listing_id, requester_id, owner_id, request_type, offered_price, message, status, expires_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, tr.getListingId());
            ps.setLong(2, tr.getRequesterId());
            ps.setLong(3, tr.getOwnerId());
            ps.setString(4, tr.getRequestType().name());
            if (tr.getOfferedPrice() != null) {
                ps.setBigDecimal(5, tr.getOfferedPrice());
            } else {
                ps.setNull(5, Types.DECIMAL);
            }
            ps.setString(6, tr.getMessage());
            ps.setString(7, tr.getStatus().name());
            if (tr.getExpiresAt() != null) {
                ps.setTimestamp(8, tr.getExpiresAt());
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    tr.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to create transaction request");
    }

    public Optional<TransactionRequest> findByIdForUpdate(Connection conn, long id) throws SQLException {
        String sql = "SELECT * FROM transaction_requests WHERE id = ? FOR UPDATE";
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

    public boolean hasActiveRequestFromUser(Connection conn, long listingId, long requesterId) throws SQLException {
        String sql = """
                SELECT 1 FROM transaction_requests
                WHERE listing_id = ? AND requester_id = ? AND status IN ('PENDING', 'ACCEPTED')
                LIMIT 1
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, listingId);
            ps.setLong(2, requesterId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void updateStatus(Connection conn, long requestId, Enums.TransactionRequestStatus status,
                             String ownerResponse, Timestamp expiresAt) throws SQLException {
        String sql = "UPDATE transaction_requests SET status = ?, owner_response = ?, expires_at = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, ownerResponse);
            if (expiresAt != null) {
                ps.setTimestamp(3, expiresAt);
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }
            ps.setLong(4, requestId);
            ps.executeUpdate();
        }
    }

    public void rejectOtherPendingForListing(Connection conn, long listingId, long acceptedRequestId, String reason) throws SQLException {
        String sql = """
                UPDATE transaction_requests
                SET status = 'REJECTED', owner_response = ?
                WHERE listing_id = ? AND id != ? AND status = 'PENDING'
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reason);
            ps.setLong(2, listingId);
            ps.setLong(3, acceptedRequestId);
            ps.executeUpdate();
        }
    }

    public List<TransactionRequest> findIncomingForOwner(long ownerId) throws SQLException {
        String sql = BASE_SELECT + " WHERE tr.owner_id = ? ORDER BY tr.created_at DESC";
        return queryList(sql, ownerId);
    }

    public List<TransactionRequest> findOutgoingForRequester(long requesterId) throws SQLException {
        String sql = BASE_SELECT + " WHERE tr.requester_id = ? ORDER BY tr.created_at DESC";
        return queryList(sql, requesterId);
    }

    private List<TransactionRequest> queryList(String sql, long userId) throws SQLException {
        List<TransactionRequest> list = new ArrayList<>();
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

    private TransactionRequest mapBareRow(ResultSet rs) throws SQLException {
        TransactionRequest tr = new TransactionRequest();
        tr.setId(rs.getLong("id"));
        tr.setListingId(rs.getLong("listing_id"));
        tr.setRequesterId(rs.getLong("requester_id"));
        tr.setOwnerId(rs.getLong("owner_id"));
        tr.setRequestType(Enums.TransactionRequestType.valueOf(rs.getString("request_type")));
        tr.setOfferedPrice(rs.getBigDecimal("offered_price"));
        tr.setMessage(rs.getString("message"));
        tr.setStatus(Enums.TransactionRequestStatus.valueOf(rs.getString("status")));
        tr.setExpiresAt(rs.getTimestamp("expires_at"));
        tr.setOwnerResponse(rs.getString("owner_response"));
        tr.setCreatedAt(rs.getTimestamp("created_at"));
        tr.setUpdatedAt(rs.getTimestamp("updated_at"));
        return tr;
    }

    private TransactionRequest mapJoinedRow(ResultSet rs) throws SQLException {
        TransactionRequest tr = mapBareRow(rs);
        tr.setListingTitle(rs.getString("listing_title"));
        tr.setListingStatus(Enums.ListingStatus.valueOf(rs.getString("listing_status")));
        tr.setListingImagePath(rs.getString("listing_image_path"));
        tr.setRequesterName(rs.getString("requester_name"));
        tr.setOwnerName(rs.getString("owner_name"));
        return tr;
    }
}

package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionDAO {

    private static final String BASE_SELECT = """
            SELECT t.*,
                   l.title AS listing_title,
                   (SELECT li.image_path FROM listing_images li
                    WHERE li.listing_id = l.id
                    ORDER BY li.is_primary DESC, li.display_order ASC, li.id ASC
                    LIMIT 1) AS listing_image_path,
                   s.full_name AS seller_name,
                   b.full_name AS buyer_name
            FROM transactions t
            JOIN listings l ON l.id = t.listing_id
            JOIN users s ON s.id = t.seller_id
            JOIN users b ON b.id = t.buyer_id
            """;

    public long create(Connection conn, Transaction tx) throws SQLException {
        String sql = """
                INSERT INTO transactions (
                    listing_id, seller_id, buyer_id, transaction_type,
                    transaction_request_id, rental_request_id, amount,
                    security_deposit, status, handover_notes, completed_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, tx.getListingId());
            ps.setLong(2, tx.getSellerId());
            ps.setLong(3, tx.getBuyerId());
            ps.setString(4, tx.getTransactionType().name());
            if (tx.getTransactionRequestId() != null) ps.setLong(5, tx.getTransactionRequestId());
            else ps.setNull(5, Types.BIGINT);
            if (tx.getRentalRequestId() != null) ps.setLong(6, tx.getRentalRequestId());
            else ps.setNull(6, Types.BIGINT);
            ps.setBigDecimal(7, tx.getAmount());
            if (tx.getSecurityDeposit() != null) ps.setBigDecimal(8, tx.getSecurityDeposit());
            else ps.setNull(8, Types.DECIMAL);
            ps.setString(9, tx.getStatus().name());
            ps.setString(10, tx.getHandoverNotes());
            if (tx.getCompletedAt() != null) ps.setTimestamp(11, tx.getCompletedAt());
            else ps.setNull(11, Types.TIMESTAMP);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    tx.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to create transaction");
    }

    public void completeByTransactionRequest(Connection conn, long requestId, String notes) throws SQLException {
        String sql = "UPDATE transactions SET status = 'COMPLETED', handover_notes = ?, completed_at = CURRENT_TIMESTAMP WHERE transaction_request_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notes);
            ps.setLong(2, requestId);
            ps.executeUpdate();
        }
    }

    public void cancelByTransactionRequest(Connection conn, long requestId, String notes) throws SQLException {
        String sql = "UPDATE transactions SET status = 'CANCELLED', handover_notes = ? WHERE transaction_request_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notes);
            ps.setLong(2, requestId);
            ps.executeUpdate();
        }
    }

    public void completeByRentalRequest(Connection conn, long rentalRequestId, String notes) throws SQLException {
        String sql = "UPDATE transactions SET status = 'COMPLETED', handover_notes = ?, completed_at = CURRENT_TIMESTAMP WHERE rental_request_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notes);
            ps.setLong(2, rentalRequestId);
            ps.executeUpdate();
        }
    }

    public Optional<Transaction> findById(long id) throws SQLException {
        String sql = BASE_SELECT + " WHERE t.id = ?";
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

    public List<Transaction> findForUser(long userId) throws SQLException {
        String sql = BASE_SELECT + """
                WHERE t.seller_id = ? OR t.buyer_id = ?
                ORDER BY t.created_at DESC
                """;
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Transaction> findAllForAdmin(int limit) throws SQLException {
        String sql = BASE_SELECT + " ORDER BY t.created_at DESC LIMIT ?";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countCompleted() throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE status = 'COMPLETED'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getLong("id"));
        t.setListingId(rs.getLong("listing_id"));
        t.setSellerId(rs.getLong("seller_id"));
        t.setBuyerId(rs.getLong("buyer_id"));
        t.setTransactionType(Enums.ListingType.valueOf(rs.getString("transaction_type")));
        long trId = rs.getLong("transaction_request_id");
        t.setTransactionRequestId(rs.wasNull() ? null : trId);
        long rrId = rs.getLong("rental_request_id");
        t.setRentalRequestId(rs.wasNull() ? null : rrId);
        t.setAmount(rs.getBigDecimal("amount"));
        t.setSecurityDeposit(rs.getBigDecimal("security_deposit"));
        t.setStatus(Enums.TransactionStatus.valueOf(rs.getString("status")));
        t.setHandoverNotes(rs.getString("handover_notes"));
        t.setCompletedAt(rs.getTimestamp("completed_at"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        t.setListingTitle(rs.getString("listing_title"));
        t.setListingImagePath(rs.getString("listing_image_path"));
        t.setSellerName(rs.getString("seller_name"));
        t.setBuyerName(rs.getString("buyer_name"));
        return t;
    }
}

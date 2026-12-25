package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Review;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public void create(Review review) throws SQLException {
        String sql = "INSERT INTO reviews (transaction_id, reviewer_id, reviewee_id, listing_id, rating, comment) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, review.getTransactionId());
            ps.setLong(2, review.getReviewerId());
            ps.setLong(3, review.getRevieweeId());
            ps.setLong(4, review.getListingId());
            ps.setInt(5, review.getRating());
            ps.setString(6, review.getComment());
            ps.executeUpdate();
        }
    }

    public boolean existsForTransactionAndReviewer(long transactionId, long reviewerId) throws SQLException {
        String sql = "SELECT 1 FROM reviews WHERE transaction_id = ? AND reviewer_id = ? LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, transactionId);
            ps.setLong(2, reviewerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Review> findReceivedByUser(long revieweeId) throws SQLException {
        String sql = """
                SELECT r.*, u.full_name AS reviewer_name, l.title AS listing_title
                FROM reviews r
                JOIN users u ON u.id = r.reviewer_id
                JOIN listings l ON l.id = r.listing_id
                WHERE r.reviewee_id = ?
                ORDER BY r.created_at DESC
                """;
        List<Review> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, revieweeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review r = new Review();
                    r.setId(rs.getLong("id"));
                    r.setTransactionId(rs.getLong("transaction_id"));
                    r.setReviewerId(rs.getLong("reviewer_id"));
                    r.setRevieweeId(rs.getLong("reviewee_id"));
                    r.setListingId(rs.getLong("listing_id"));
                    r.setRating(rs.getInt("rating"));
                    r.setComment(rs.getString("comment"));
                    r.setCreatedAt(rs.getTimestamp("created_at"));
                    r.setReviewerName(rs.getString("reviewer_name"));
                    r.setListingTitle(rs.getString("listing_title"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public double averageRatingForUser(long revieweeId) throws SQLException {
        String sql = "SELECT AVG(rating) FROM reviews WHERE reviewee_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, revieweeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }
}

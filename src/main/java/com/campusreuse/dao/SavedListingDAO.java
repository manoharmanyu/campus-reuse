package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Listing;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SavedListingDAO {

    public boolean isSaved(long userId, long listingId) throws SQLException {
        String sql = "SELECT 1 FROM saved_listings WHERE user_id = ? AND listing_id = ? LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, listingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean toggle(long userId, long listingId) throws SQLException {
        if (isSaved(userId, listingId)) {
            String del = "DELETE FROM saved_listings WHERE user_id = ? AND listing_id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(del)) {
                ps.setLong(1, userId);
                ps.setLong(2, listingId);
                ps.executeUpdate();
            }
            return false;
        } else {
            String ins = "INSERT INTO saved_listings (user_id, listing_id) VALUES (?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(ins)) {
                ps.setLong(1, userId);
                ps.setLong(2, listingId);
                ps.executeUpdate();
            }
            return true;
        }
    }

    public List<Listing> findSavedByUser(long userId) throws SQLException {
        String sql = """
                SELECT l.*, c.name AS category_name, c.slug AS category_slug,
                       u.full_name AS seller_name, u.department AS seller_department,
                       u.academic_year AS seller_academic_year, u.account_status AS seller_account_status,
                       (SELECT li.image_path FROM listing_images li
                        WHERE li.listing_id = l.id
                        ORDER BY li.is_primary DESC, li.display_order ASC, li.id ASC
                        LIMIT 1) AS primary_image_path
                FROM saved_listings sl
                JOIN listings l ON l.id = sl.listing_id
                JOIN categories c ON c.id = l.category_id
                JOIN users u ON u.id = l.seller_id
                WHERE sl.user_id = ? AND l.status != 'REMOVED'
                ORDER BY sl.created_at DESC
                """;
        List<Listing> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Listing l = new Listing();
                    l.setId(rs.getLong("id"));
                    l.setSellerId(rs.getLong("seller_id"));
                    l.setCategoryId(rs.getInt("category_id"));
                    l.setTitle(rs.getString("title"));
                    l.setDescription(rs.getString("description"));
                    l.setListingType(Enums.ListingType.valueOf(rs.getString("listing_type")));
                    l.setProductCondition(Enums.ProductCondition.valueOf(rs.getString("product_condition")));
                    l.setPrice(rs.getBigDecimal("price"));
                    String dur = rs.getString("rental_duration_type");
                    if (dur != null) l.setRentalDurationType(Enums.RentalDurationType.valueOf(dur));
                    l.setCustomDurationLabel(rs.getString("custom_duration_label"));
                    l.setLocationCampus(rs.getString("location_campus"));
                    l.setCollegeName(rs.getString("college_name"));
                    l.setStatus(Enums.ListingStatus.valueOf(rs.getString("status")));
                    l.setDemo(rs.getBoolean("is_demo"));
                    l.setCreatedAt(rs.getTimestamp("created_at"));
                    l.setCategoryName(rs.getString("category_name"));
                    l.setCategorySlug(rs.getString("category_slug"));
                    l.setSellerName(rs.getString("seller_name"));
                    l.setSellerAccountStatus(Enums.AccountStatus.valueOf(rs.getString("seller_account_status")));
                    l.setPrimaryImagePath(rs.getString("primary_image_path"));
                    l.setSavedByCurrentUser(true);
                    list.add(l);
                }
            }
        }
        return list;
    }
}

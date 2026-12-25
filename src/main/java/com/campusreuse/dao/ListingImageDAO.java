package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.ListingImage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ListingImageDAO {

    public void addImage(Connection conn, long listingId, String imagePath, boolean isPrimary, int displayOrder) throws SQLException {
        String sql = "INSERT INTO listing_images (listing_id, image_path, is_primary, display_order) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, listingId);
            ps.setString(2, imagePath);
            ps.setBoolean(3, isPrimary);
            ps.setInt(4, displayOrder);
            ps.executeUpdate();
        }
    }

    public List<ListingImage> findByListingId(long listingId) throws SQLException {
        String sql = "SELECT * FROM listing_images WHERE listing_id = ? ORDER BY is_primary DESC, display_order ASC, id ASC";
        List<ListingImage> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, listingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ListingImage img = new ListingImage();
                    img.setId(rs.getLong("id"));
                    img.setListingId(rs.getLong("listing_id"));
                    img.setImagePath(rs.getString("image_path"));
                    img.setPrimary(rs.getBoolean("is_primary"));
                    img.setDisplayOrder(rs.getInt("display_order"));
                    img.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(img);
                }
            }
        }
        return list;
    }
}

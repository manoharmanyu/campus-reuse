package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDAO {

    public List<Category> findAllActiveWithCounts() throws SQLException {
        String sql = """
                SELECT c.*,
                       (SELECT COUNT(*) FROM listings l WHERE l.category_id = c.id AND l.status = 'AVAILABLE') AS active_count
                FROM categories c
                WHERE c.is_active = TRUE
                ORDER BY c.display_order ASC, c.name ASC
                """;
        List<Category> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = mapRow(rs);
                c.setActiveListingCount(rs.getInt("active_count"));
                list.add(c);
            }
        }
        return list;
    }

    public List<Category> findAll() throws SQLException {
        String sql = """
                SELECT c.*,
                       (SELECT COUNT(*) FROM listings l WHERE l.category_id = c.id AND l.status = 'AVAILABLE') AS active_count
                FROM categories c
                ORDER BY c.display_order ASC, c.name ASC
                """;
        List<Category> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = mapRow(rs);
                c.setActiveListingCount(rs.getInt("active_count"));
                list.add(c);
            }
        }
        return list;
    }

    public Optional<Category> findById(int id) throws SQLException {
        String sql = "SELECT * FROM categories WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int create(Connection conn, Category category) throws SQLException {
        String sql = "INSERT INTO categories (name, slug, description, icon_name, display_order, is_active) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getSlug());
            ps.setString(3, category.getDescription());
            ps.setString(4, category.getIconName() != null ? category.getIconName() : "bi-box-seam");
            ps.setInt(5, category.getDisplayOrder());
            ps.setBoolean(6, category.isActive());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    category.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to create category");
    }

    public void setActive(Connection conn, int categoryId, boolean active) throws SQLException {
        String sql = "UPDATE categories SET is_active = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, categoryId);
            ps.executeUpdate();
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setSlug(rs.getString("slug"));
        c.setDescription(rs.getString("description"));
        c.setIconName(rs.getString("icon_name"));
        c.setDisplayOrder(rs.getInt("display_order"));
        c.setActive(rs.getBoolean("is_active"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        return c;
    }
}

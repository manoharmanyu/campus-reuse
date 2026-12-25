package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Listing;
import com.campusreuse.model.ListingFilter;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ListingDAO {

    private static final String BASE_SELECT = """
            SELECT l.*,
                   c.name AS category_name, c.slug AS category_slug,
                   u.full_name AS seller_name, u.department AS seller_department,
                   u.academic_year AS seller_academic_year, u.account_status AS seller_account_status,
                   (SELECT li.image_path FROM listing_images li
                    WHERE li.listing_id = l.id
                    ORDER BY li.is_primary DESC, li.display_order ASC, li.id ASC
                    LIMIT 1) AS primary_image_path
            FROM listings l
            JOIN categories c ON c.id = l.category_id
            JOIN users u ON u.id = l.seller_id
            """;

    public long create(Connection conn, Listing listing) throws SQLException {
        String sql = """
                INSERT INTO listings (
                    seller_id, category_id, title, brand_model, description, listing_type,
                    product_condition, item_age_usage, price, rental_duration_type, custom_duration_label,
                    security_deposit, rental_terms, location_campus, college_name,
                    status, relisted_from_listing_id, is_demo
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, listing.getSellerId());
            ps.setInt(2, listing.getCategoryId());
            ps.setString(3, listing.getTitle());
            ps.setString(4, listing.getBrandModel());
            ps.setString(5, listing.getDescription());
            ps.setString(6, listing.getListingType().name());
            ps.setString(7, listing.getProductCondition().name());
            ps.setString(8, listing.getItemAgeUsage());
            ps.setBigDecimal(9, listing.getPrice() != null ? listing.getPrice() : BigDecimal.ZERO);
            if (listing.getRentalDurationType() != null) {
                ps.setString(10, listing.getRentalDurationType().name());
            } else {
                ps.setNull(10, Types.VARCHAR);
            }
            ps.setString(11, listing.getCustomDurationLabel());
            if (listing.getSecurityDeposit() != null) {
                ps.setBigDecimal(12, listing.getSecurityDeposit());
            } else {
                ps.setNull(12, Types.DECIMAL);
            }
            ps.setString(13, listing.getRentalTerms());
            ps.setString(14, listing.getLocationCampus());
            ps.setString(15, listing.getCollegeName());
            ps.setString(16, listing.getStatus().name());
            if (listing.getRelistedFromListingId() != null) {
                ps.setLong(17, listing.getRelistedFromListingId());
            } else {
                ps.setNull(17, Types.BIGINT);
            }
            ps.setBoolean(18, listing.isDemo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    listing.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to create listing");
    }

    public void update(Connection conn, Listing listing) throws SQLException {
        String sql = """
                UPDATE listings
                SET category_id = ?, title = ?, brand_model = ?, description = ?,
                    product_condition = ?, item_age_usage = ?, price = ?, rental_duration_type = ?,
                    custom_duration_label = ?, security_deposit = ?, rental_terms = ?,
                    location_campus = ?
                WHERE id = ? AND seller_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, listing.getCategoryId());
            ps.setString(2, listing.getTitle());
            ps.setString(3, listing.getBrandModel());
            ps.setString(4, listing.getDescription());
            ps.setString(5, listing.getProductCondition().name());
            ps.setString(6, listing.getItemAgeUsage());
            ps.setBigDecimal(7, listing.getPrice() != null ? listing.getPrice() : BigDecimal.ZERO);
            if (listing.getRentalDurationType() != null) {
                ps.setString(8, listing.getRentalDurationType().name());
            } else {
                ps.setNull(8, Types.VARCHAR);
            }
            ps.setString(9, listing.getCustomDurationLabel());
            if (listing.getSecurityDeposit() != null) {
                ps.setBigDecimal(10, listing.getSecurityDeposit());
            } else {
                ps.setNull(10, Types.DECIMAL);
            }
            ps.setString(11, listing.getRentalTerms());
            ps.setString(12, listing.getLocationCampus());
            ps.setLong(13, listing.getId());
            ps.setLong(14, listing.getSellerId());
            ps.executeUpdate();
        }
    }

    public Optional<Listing> findById(long id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return findById(conn, id);
        }
    }

    public Optional<Listing> findById(Connection conn, long id) throws SQLException {
        String sql = BASE_SELECT + " WHERE l.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Pessimistic row lock (SELECT ... FOR UPDATE) inside a transaction to prevent
     * concurrent double-reservations, double-buys, or overlapping rentals.
     */
    public Optional<Listing> findByIdForUpdate(Connection conn, long id) throws SQLException {
        String sql = "SELECT * FROM listings WHERE id = ? FOR UPDATE";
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

    /**
     * Atomic conditional reservation update: succeeds ONLY if the listing is currently AVAILABLE.
     */
    public boolean reserveIfAvailable(Connection conn, long listingId, long buyerId, Timestamp reservedUntil) throws SQLException {
        String sql = """
                UPDATE listings
                SET status = 'RESERVED', reserved_by_user_id = ?, reserved_until = ?
                WHERE id = ? AND status = 'AVAILABLE'
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, buyerId);
            ps.setTimestamp(2, reservedUntil);
            ps.setLong(3, listingId);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Atomic status transition with expected-status precondition.
     */
    public boolean transitionStatus(Connection conn, long listingId, Enums.ListingStatus expectedCurrent,
                                    Enums.ListingStatus nextStatus, boolean clearReservation) throws SQLException {
        String sql = clearReservation
                ? "UPDATE listings SET status = ?, reserved_by_user_id = NULL, reserved_until = NULL WHERE id = ? AND status = ?"
                : "UPDATE listings SET status = ? WHERE id = ? AND status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nextStatus.name());
            ps.setLong(2, listingId);
            ps.setString(3, expectedCurrent.name());
            return ps.executeUpdate() == 1;
        }
    }

    public void forceStatusByAdmin(Connection conn, long listingId, Enums.ListingStatus status) throws SQLException {
        String sql = "UPDATE listings SET status = ?, reserved_by_user_id = NULL, reserved_until = NULL WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, listingId);
            ps.executeUpdate();
        }
    }

    /**
     * Releases any expired RESERVED listings back to AVAILABLE and expires their ACCEPTED transaction requests.
     */
    public int releaseExpiredReservations(Connection conn) throws SQLException {
        String expireReqSql = """
                UPDATE transaction_requests
                SET status = 'EXPIRED'
                WHERE status = 'ACCEPTED' AND expires_at IS NOT NULL AND expires_at < CURRENT_TIMESTAMP
                """;
        try (PreparedStatement ps = conn.prepareStatement(expireReqSql)) {
            ps.executeUpdate();
        }

        String sql = """
                UPDATE listings
                SET status = 'AVAILABLE', reserved_by_user_id = NULL, reserved_until = NULL
                WHERE status = 'RESERVED' AND reserved_until IS NOT NULL AND reserved_until < CURRENT_TIMESTAMP
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            return ps.executeUpdate();
        }
    }

    public void incrementViewCount(long listingId) throws SQLException {
        String sql = "UPDATE listings SET view_count = view_count + 1 WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, listingId);
            ps.executeUpdate();
        }
    }

    public List<Listing> search(ListingFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append(" WHERE l.status != 'REMOVED' AND u.account_status != 'SUSPENDED'");

        List<Object> params = new ArrayList<>();

        if (!filter.isIncludeUnavailable()) {
            sql.append(" AND l.status = 'AVAILABLE'");
        }
        if (filter.getQuery() != null && !filter.getQuery().isBlank()) {
            sql.append(" AND (LOWER(l.title) LIKE ? OR LOWER(l.description) LIKE ? OR LOWER(c.name) LIKE ?)");
            String like = "%" + filter.getQuery().trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (filter.getCategoryId() != null) {
            sql.append(" AND l.category_id = ?");
            params.add(filter.getCategoryId());
        }
        if (filter.getListingType() != null) {
            sql.append(" AND l.listing_type = ?");
            params.add(filter.getListingType().name());
        }
        if (filter.getCondition() != null) {
            sql.append(" AND l.product_condition = ?");
            params.add(filter.getCondition().name());
        }
        if (filter.getMinPrice() != null) {
            sql.append(" AND l.price >= ?");
            params.add(filter.getMinPrice());
        }
        if (filter.getMaxPrice() != null) {
            sql.append(" AND l.price <= ?");
            params.add(filter.getMaxPrice());
        }
        if (filter.getCollegeName() != null && !filter.getCollegeName().isBlank()) {
            sql.append(" AND LOWER(l.college_name) LIKE ?");
            params.add("%" + filter.getCollegeName().trim().toLowerCase() + "%");
        }
        if (filter.getCampus() != null && !filter.getCampus().isBlank()) {
            sql.append(" AND LOWER(l.location_campus) LIKE ?");
            params.add("%" + filter.getCampus().trim().toLowerCase() + "%");
        }

        // Whitelisted ORDER BY (never concatenate untrusted sort strings)
        String sortClause = switch (filter.getSortBy() == null ? "newest" : filter.getSortBy()) {
            case "price_asc" -> " ORDER BY l.price ASC, l.created_at DESC";
            case "price_desc" -> " ORDER BY l.price DESC, l.created_at DESC";
            default -> " ORDER BY l.created_at DESC, l.id DESC";
        };
        sql.append(sortClause);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(Math.min(Math.max(filter.getLimit(), 1), 100));
        params.add(Math.max(filter.getOffset(), 0));

        List<Listing> results = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public List<Listing> findBySellerId(long sellerId, Enums.ListingStatus statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append(" WHERE l.seller_id = ? AND l.status != 'REMOVED'");
        if (statusFilter != null) {
            sql.append(" AND l.status = ?");
        }
        sql.append(" ORDER BY l.created_at DESC");

        List<Listing> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setLong(1, sellerId);
            if (statusFilter != null) {
                ps.setString(2, statusFilter.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Listing> findAllForAdmin(int limit, int offset) throws SQLException {
        String sql = BASE_SELECT + " ORDER BY l.created_at DESC LIMIT ? OFFSET ?";
        List<Listing> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countByStatus(Enums.ListingStatus status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM listings WHERE status = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countAllNonRemoved() throws SQLException {
        String sql = "SELECT COUNT(*) FROM listings WHERE status != 'REMOVED'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object p = params.get(i);
            int idx = i + 1;
            if (p instanceof String s) ps.setString(idx, s);
            else if (p instanceof Integer iv) ps.setInt(idx, iv);
            else if (p instanceof Long lv) ps.setLong(idx, lv);
            else if (p instanceof BigDecimal bd) ps.setBigDecimal(idx, bd);
            else ps.setObject(idx, p);
        }
    }

    private Listing mapBareRow(ResultSet rs) throws SQLException {
        Listing l = new Listing();
        l.setId(rs.getLong("id"));
        l.setSellerId(rs.getLong("seller_id"));
        l.setCategoryId(rs.getInt("category_id"));
        l.setTitle(rs.getString("title"));
        l.setBrandModel(rs.getString("brand_model"));
        l.setDescription(rs.getString("description"));
        l.setListingType(Enums.ListingType.valueOf(rs.getString("listing_type")));
        l.setProductCondition(Enums.ProductCondition.valueOf(rs.getString("product_condition")));
        l.setItemAgeUsage(rs.getString("item_age_usage"));
        l.setPrice(rs.getBigDecimal("price"));
        String dur = rs.getString("rental_duration_type");
        if (dur != null) l.setRentalDurationType(Enums.RentalDurationType.valueOf(dur));
        l.setCustomDurationLabel(rs.getString("custom_duration_label"));
        l.setSecurityDeposit(rs.getBigDecimal("security_deposit"));
        l.setRentalTerms(rs.getString("rental_terms"));
        l.setLocationCampus(rs.getString("location_campus"));
        l.setCollegeName(rs.getString("college_name"));
        l.setStatus(Enums.ListingStatus.valueOf(rs.getString("status")));
        long resBy = rs.getLong("reserved_by_user_id");
        l.setReservedByUserId(rs.wasNull() ? null : resBy);
        l.setReservedUntil(rs.getTimestamp("reserved_until"));
        long relistFrom = rs.getLong("relisted_from_listing_id");
        l.setRelistedFromListingId(rs.wasNull() ? null : relistFrom);
        l.setDemo(rs.getBoolean("is_demo"));
        l.setViewCount(rs.getInt("view_count"));
        l.setCreatedAt(rs.getTimestamp("created_at"));
        l.setUpdatedAt(rs.getTimestamp("updated_at"));
        return l;
    }

    private Listing mapRow(ResultSet rs) throws SQLException {
        Listing l = mapBareRow(rs);
        l.setCategoryName(rs.getString("category_name"));
        l.setCategorySlug(rs.getString("category_slug"));
        l.setSellerName(rs.getString("seller_name"));
        l.setSellerDepartment(rs.getString("seller_department"));
        l.setSellerAcademicYear(rs.getString("seller_academic_year"));
        l.setSellerAccountStatus(Enums.AccountStatus.valueOf(rs.getString("seller_account_status")));
        l.setPrimaryImagePath(rs.getString("primary_image_path"));
        return l;
    }
}

package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;

import java.sql.*;
import java.util.Optional;

public class PasswordResetTokenDAO {

    public void create(Connection conn, long userId, String tokenHash, Timestamp expiresAt) throws SQLException {
        String sql = "INSERT INTO password_reset_tokens (user_id, token_hash, expires_at) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, tokenHash);
            ps.setTimestamp(3, expiresAt);
            ps.executeUpdate();
        }
    }

    public Optional<Long> consumeValidToken(Connection conn, String tokenHash) throws SQLException {
        String findSql = """
                SELECT id, user_id FROM password_reset_tokens
                WHERE token_hash = ? AND used_at IS NULL AND expires_at > CURRENT_TIMESTAMP
                FOR UPDATE
                """;
        try (PreparedStatement ps = conn.prepareStatement(findSql)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                long tokenId = rs.getLong("id");
                long userId = rs.getLong("user_id");
                String markSql = "UPDATE password_reset_tokens SET used_at = CURRENT_TIMESTAMP WHERE id = ?";
                try (PreparedStatement mark = conn.prepareStatement(markSql)) {
                    mark.setLong(1, tokenId);
                    mark.executeUpdate();
                }
                return Optional.of(userId);
            }
        }
    }

    public void invalidateUnusedForUser(Connection conn, long userId) throws SQLException {
        String sql = "UPDATE password_reset_tokens SET used_at = CURRENT_TIMESTAMP WHERE user_id = ? AND used_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }
}

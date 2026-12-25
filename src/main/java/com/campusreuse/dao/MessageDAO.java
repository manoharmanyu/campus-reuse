package com.campusreuse.dao;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.model.Message;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MessageDAO {

    public long send(Connection conn, Long listingId, long senderId, long receiverId, String body) throws SQLException {
        String sql = "INSERT INTO messages (listing_id, sender_id, receiver_id, body) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (listingId != null) ps.setLong(1, listingId);
            else ps.setNull(1, Types.BIGINT);
            ps.setLong(2, senderId);
            ps.setLong(3, receiverId);
            ps.setString(4, body);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Failed to insert message");
    }

    /**
     * Fetches messages strictly between currentUserId and peerUserId (enforcing participant authorization).
     */
    public List<Message> findConversation(long currentUserId, long peerUserId, Long listingId) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT m.*, s.full_name AS sender_name, r.full_name AS receiver_name, l.title AS listing_title
                FROM messages m
                JOIN users s ON s.id = m.sender_id
                JOIN users r ON r.id = m.receiver_id
                LEFT JOIN listings l ON l.id = m.listing_id
                WHERE ((m.sender_id = ? AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = ?))
                """);
        if (listingId != null) {
            sql.append(" AND (m.listing_id = ? OR m.listing_id IS NULL)");
        }
        sql.append(" ORDER BY m.created_at ASC, m.id ASC");

        List<Message> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setLong(1, currentUserId);
            ps.setLong(2, peerUserId);
            ps.setLong(3, peerUserId);
            ps.setLong(4, currentUserId);
            if (listingId != null) {
                ps.setLong(5, listingId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Returns distinct conversation partners for the inbox, ordered by latest activity.
     */
    public List<Map<String, Object>> findInboxPartners(long currentUserId) throws SQLException {
        String sql = """
                SELECT m.*, s.full_name AS sender_name, r.full_name AS receiver_name, l.title AS listing_title
                FROM messages m
                JOIN users s ON s.id = m.sender_id
                JOIN users r ON r.id = m.receiver_id
                LEFT JOIN listings l ON l.id = m.listing_id
                WHERE m.sender_id = ? OR m.receiver_id = ?
                ORDER BY m.created_at DESC, m.id DESC
                """;
        Map<Long, Map<String, Object>> byPeer = new LinkedHashMap<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, currentUserId);
            ps.setLong(2, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long senderId = rs.getLong("sender_id");
                    long receiverId = rs.getLong("receiver_id");
                    long peerId = (senderId == currentUserId) ? receiverId : senderId;
                    String peerName = (senderId == currentUserId) ? rs.getString("receiver_name") : rs.getString("sender_name");
                    boolean unreadForMe = (receiverId == currentUserId && !rs.getBoolean("is_read"));

                    Map<String, Object> existing = byPeer.get(peerId);
                    if (existing == null) {
                        Map<String, Object> entry = new LinkedHashMap<>();
                        entry.put("peerId", peerId);
                        entry.put("peerName", peerName);
                        long lid = rs.getLong("listing_id");
                        entry.put("listingId", rs.wasNull() ? null : lid);
                        entry.put("listingTitle", rs.getString("listing_title"));
                        entry.put("lastMessage", rs.getString("body"));
                        entry.put("lastAt", rs.getTimestamp("created_at"));
                        entry.put("unreadCount", unreadForMe ? 1 : 0);
                        byPeer.put(peerId, entry);
                    } else if (unreadForMe) {
                        existing.put("unreadCount", ((Integer) existing.get("unreadCount")) + 1);
                    }
                }
            }
        }
        return new ArrayList<>(byPeer.values());
    }

    public void markConversationRead(long currentUserId, long peerUserId) throws SQLException {
        String sql = "UPDATE messages SET is_read = TRUE WHERE receiver_id = ? AND sender_id = ? AND is_read = FALSE";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, currentUserId);
            ps.setLong(2, peerUserId);
            ps.executeUpdate();
        }
    }

    public int countRecentSentByUser(long senderId, int withinSeconds) throws SQLException {
        String sql = "SELECT COUNT(*) FROM messages WHERE sender_id = ? AND created_at > ?";
        Timestamp cutoff = new Timestamp(System.currentTimeMillis() - withinSeconds * 1000L);
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, senderId);
            ps.setTimestamp(2, cutoff);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countUnreadForUser(long userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND is_read = FALSE";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Message mapRow(ResultSet rs) throws SQLException {
        Message m = new Message();
        m.setId(rs.getLong("id"));
        long lid = rs.getLong("listing_id");
        m.setListingId(rs.wasNull() ? null : lid);
        m.setSenderId(rs.getLong("sender_id"));
        m.setReceiverId(rs.getLong("receiver_id"));
        m.setBody(rs.getString("body"));
        m.setRead(rs.getBoolean("is_read"));
        m.setCreatedAt(rs.getTimestamp("created_at"));
        m.setSenderName(rs.getString("sender_name"));
        m.setReceiverName(rs.getString("receiver_name"));
        m.setListingTitle(rs.getString("listing_title"));
        return m;
    }
}

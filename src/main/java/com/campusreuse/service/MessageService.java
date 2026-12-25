package com.campusreuse.service;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.dao.ListingDAO;
import com.campusreuse.dao.MessageDAO;
import com.campusreuse.dao.NotificationDAO;
import com.campusreuse.dao.UserDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Message;
import com.campusreuse.model.User;
import com.campusreuse.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class MessageService {
    private static final int MAX_MESSAGES_PER_MINUTE = 15;

    private final MessageDAO messageDAO = new MessageDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ListingDAO listingDAO = new ListingDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public long sendMessage(long senderId, long receiverId, Long listingId, String body) throws SQLException {
        if (senderId == receiverId) {
            throw new ServiceException(400, "You cannot message yourself.");
        }
        if (!ValidationUtil.isValidLength(body, 1, 2000)) {
            throw new ServiceException(400, "Message must be between 1 and 2000 characters.");
        }

        User sender = userDAO.findById(senderId)
                .orElseThrow(() -> new ServiceException(401, "Sender not found."));
        if (sender.getAccountStatus() == Enums.AccountStatus.SUSPENDED) {
            throw new ServiceException(403, "Suspended accounts cannot send messages.");
        }
        User receiver = userDAO.findById(receiverId)
                .orElseThrow(() -> new ServiceException(404, "Recipient not found."));
        if (receiver.getAccountStatus() == Enums.AccountStatus.SUSPENDED) {
            throw new ServiceException(403, "Recipient account is unavailable.");
        }
        if (listingId != null && listingDAO.findById(listingId).isEmpty()) {
            throw new ServiceException(404, "Referenced listing not found.");
        }

        // Anti-spam server-side rate limit
        int recent = messageDAO.countRecentSentByUser(senderId, 60);
        if (recent >= MAX_MESSAGES_PER_MINUTE) {
            throw new ServiceException(429, "You are sending messages too quickly. Please wait a moment.");
        }

        String trimmed = body.trim();
        return DatabaseConfig.inTransaction(conn -> {
            long msgId = messageDAO.send(conn, listingId, senderId, receiverId, trimmed);
            notificationDAO.create(conn, receiverId, "NEW_MESSAGE",
                    "New message from " + sender.getFullName(),
                    trimmed.length() > 120 ? trimmed.substring(0, 117) + "..." : trimmed,
                    "/messages?peer=" + senderId + (listingId != null ? "&listing=" + listingId : ""));
            return msgId;
        });
    }

    public List<Message> getConversation(long currentUserId, long peerUserId, Long listingId) throws SQLException {
        // Strictly scoped to currentUserId <-> peerUserId to prevent IDOR access to other users' threads
        messageDAO.markConversationRead(currentUserId, peerUserId);
        return messageDAO.findConversation(currentUserId, peerUserId, listingId);
    }
}

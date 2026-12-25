package com.campusreuse.controller;

import com.campusreuse.dao.ListingDAO;
import com.campusreuse.dao.MessageDAO;
import com.campusreuse.dao.UserDAO;
import com.campusreuse.model.Message;
import com.campusreuse.model.User;
import com.campusreuse.service.MessageService;
import com.campusreuse.service.ServiceException;
import com.campusreuse.util.JsonUtil;
import com.campusreuse.util.SessionUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/messages", "/messages/send", "/messages/thread"})
public class MessageServlet extends BaseServlet {
    private final MessageDAO messageDAO = new MessageDAO();
    private final MessageService messageService = new MessageService();
    private final UserDAO userDAO = new UserDAO();
    private final ListingDAO listingDAO = new ListingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            User me = requireCurrentUser(req);
            Long peerId = ValidationUtil.parsePositiveLong(req.getParameter("peer"));
            Long listingId = ValidationUtil.parsePositiveLong(req.getParameter("listing"));

            if ("/messages/thread".equals(path)) {
                if (peerId == null) {
                    JsonUtil.writeError(resp, 400, "Missing peer user ID.");
                    return;
                }
                List<Message> msgs = messageService.getConversation(me.getId(), peerId, listingId);
                List<Map<String, Object>> payload = msgs.stream().map(m -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", m.getId());
                    item.put("senderId", m.getSenderId());
                    item.put("senderName", m.getSenderName());
                    item.put("mine", m.getSenderId() == me.getId());
                    item.put("body", m.getBody());
                    item.put("createdAt", m.getCreatedAt() != null ? m.getCreatedAt().toString() : "");
                    return item;
                }).toList();
                JsonUtil.writeJson(resp, 200, Map.of("ok", true, "messages", payload));
                return;
            }

            List<Map<String, Object>> conversations = messageDAO.findInboxPartners(me.getId());
            if (peerId == null && !conversations.isEmpty()) {
                peerId = (Long) conversations.get(0).get("peerId");
            }

            if (peerId != null && !peerId.equals(me.getId())) {
                User peer = userDAO.findById(peerId).orElse(null);
                if (peer != null) {
                    req.setAttribute("activePeer", peer);
                    req.setAttribute("activeMessages", messageService.getConversation(me.getId(), peerId, listingId));
                }
            }
            if (listingId != null) {
                listingDAO.findById(listingId).ifPresent(l -> req.setAttribute("contextListing", l));
            }

            req.setAttribute("conversations", conversations);
            req.setAttribute("pageTitle", "Messages — Campus Reuse");
            render(req, resp, "messages/index.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean ajax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"))
                || (req.getHeader("Accept") != null && req.getHeader("Accept").contains("application/json"));
        try {
            User me = requireCurrentUser(req);
            Long receiverId = ValidationUtil.parsePositiveLong(req.getParameter("receiverId"));
            Long listingId = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
            String body = req.getParameter("body");

            if (receiverId == null) {
                throw new ServiceException(400, "Recipient is required.");
            }
            long msgId = messageService.sendMessage(me.getId(), receiverId, listingId, body);
            if (ajax) {
                JsonUtil.writeJson(resp, 200, Map.of(
                        "ok", true,
                        "messageId", msgId,
                        "senderName", me.getFullName(),
                        "body", body.trim()
                ));
            } else {
                SessionUtil.setFlashSuccess(req, "Message sent.");
                resp.sendRedirect(req.getContextPath() + "/messages?peer=" + receiverId
                        + (listingId != null ? "&listing=" + listingId : ""));
            }
        } catch (ServiceException e) {
            if (ajax) {
                JsonUtil.writeError(resp, e.getStatusCode(), e.getMessage());
            } else {
                handleError(req, resp, e, "/messages");
            }
        } catch (Exception e) {
            if (ajax) {
                JsonUtil.writeError(resp, 500, "Could not send message.");
            } else {
                handleError(req, resp, e, "/messages");
            }
        }
    }
}

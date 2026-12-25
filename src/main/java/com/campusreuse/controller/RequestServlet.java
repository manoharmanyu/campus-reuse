package com.campusreuse.controller;

import com.campusreuse.dao.TransactionRequestDAO;
import com.campusreuse.model.User;
import com.campusreuse.service.ServiceException;
import com.campusreuse.service.TransactionService;
import com.campusreuse.util.SessionUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet(urlPatterns = {"/requests", "/requests/create", "/requests/respond", "/requests/complete", "/requests/cancel"})
public class RequestServlet extends BaseServlet {
    private final TransactionRequestDAO txReqDAO = new TransactionRequestDAO();
    private final TransactionService transactionService = new TransactionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = requireCurrentUser(req);
            transactionService.releaseExpiredReservations();
            req.setAttribute("incomingRequests", txReqDAO.findIncomingForOwner(user.getId()));
            req.setAttribute("outgoingRequests", txReqDAO.findOutgoingForRequester(user.getId()));
            req.setAttribute("pageTitle", "Purchase & Giveaway Requests — Campus Reuse");
            render(req, resp, "requests/manage.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String fallback = "/requests";
        try {
            User user = requireCurrentUser(req);
            switch (path) {
                case "/requests/create" -> {
                    Long listingId = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
                    if (listingId == null) throw new ServiceException(400, "Invalid listing ID.");
                    fallback = "/listing?id=" + listingId;
                    BigDecimal offer = ValidationUtil.parseNonNegativeDecimal(req.getParameter("offeredPrice"));
                    String message = req.getParameter("message");
                    transactionService.createPurchaseOrClaimRequest(user.getId(), listingId, offer, message);
                    SessionUtil.setFlashSuccess(req, "Your request has been sent to the student owner!");
                    resp.sendRedirect(req.getContextPath() + "/requests");
                }
                case "/requests/respond" -> {
                    Long reqId = ValidationUtil.parsePositiveLong(req.getParameter("requestId"));
                    String decision = req.getParameter("decision");
                    if (reqId == null || decision == null) throw new ServiceException(400, "Invalid decision parameters.");
                    boolean accept = "accept".equalsIgnoreCase(decision);
                    transactionService.respondToTransactionRequest(user.getId(), reqId, accept, req.getParameter("ownerResponse"));
                    SessionUtil.setFlashSuccess(req, accept
                            ? "Request accepted! The listing is now RESERVED for this student."
                            : "Request declined.");
                    resp.sendRedirect(req.getContextPath() + "/requests");
                }
                case "/requests/complete" -> {
                    Long reqId = ValidationUtil.parsePositiveLong(req.getParameter("requestId"));
                    if (reqId == null) throw new ServiceException(400, "Invalid request ID.");
                    transactionService.completeTransactionRequest(user.getId(), reqId, req.getParameter("handoverNotes"));
                    SessionUtil.setFlashSuccess(req, "Handover confirmed! The listing status has been updated automatically.");
                    resp.sendRedirect(req.getContextPath() + "/transactions");
                }
                case "/requests/cancel" -> {
                    Long reqId = ValidationUtil.parsePositiveLong(req.getParameter("requestId"));
                    if (reqId == null) throw new ServiceException(400, "Invalid request ID.");
                    transactionService.cancelAcceptedTransactionRequest(user.getId(), reqId, "Cancelled by participant.");
                    SessionUtil.setFlashSuccess(req, "Request cancelled and reservation released.");
                    resp.sendRedirect(req.getContextPath() + "/requests");
                }
                default -> resp.sendError(404);
            }
        } catch (Exception e) {
            handleError(req, resp, e, fallback);
        }
    }
}

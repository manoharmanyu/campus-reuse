package com.campusreuse.controller;

import com.campusreuse.dao.ReportDAO;
import com.campusreuse.dao.ReviewDAO;
import com.campusreuse.dao.TransactionDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Report;
import com.campusreuse.model.Review;
import com.campusreuse.model.Transaction;
import com.campusreuse.model.User;
import com.campusreuse.service.ServiceException;
import com.campusreuse.util.SessionUtil;
import com.campusreuse.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/reviews/create", "/reports/create"})
public class ReviewReportServlet extends BaseServlet {
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            User me = requireCurrentUser(req);
            if ("/reviews/create".equals(path)) {
                Long txId = ValidationUtil.parsePositiveLong(req.getParameter("transactionId"));
                Integer rating = ValidationUtil.parsePositiveInt(req.getParameter("rating"));
                String comment = ValidationUtil.trimToNull(req.getParameter("comment"));

                if (txId == null || rating == null || rating < 1 || rating > 5) {
                    throw new ServiceException(400, "Please provide a valid star rating between 1 and 5.");
                }
                Transaction tx = transactionDAO.findById(txId)
                        .orElseThrow(() -> new ServiceException(404, "Transaction not found."));
                if (tx.getStatus() != Enums.TransactionStatus.COMPLETED) {
                    throw new ServiceException(409, "Reviews can only be submitted for completed transactions.");
                }
                if (tx.getBuyerId() != me.getId() && tx.getSellerId() != me.getId()) {
                    throw new ServiceException(403, "You are not a participant in this transaction.");
                }
                if (reviewDAO.existsForTransactionAndReviewer(txId, me.getId())) {
                    throw new ServiceException(409, "You have already reviewed this transaction.");
                }

                Review review = new Review();
                review.setTransactionId(txId);
                review.setReviewerId(me.getId());
                review.setRevieweeId(tx.getSellerId() == me.getId() ? tx.getBuyerId() : tx.getSellerId());
                review.setListingId(tx.getListingId());
                review.setRating(rating);
                review.setComment(comment != null && comment.length() > 600 ? comment.substring(0, 600) : comment);
                reviewDAO.create(review);

                SessionUtil.setFlashSuccess(req, "Thank you! Your review has been published.");
                resp.sendRedirect(req.getContextPath() + "/transactions");
            } else {
                Long listingId = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
                Long userId = ValidationUtil.parsePositiveLong(req.getParameter("userId"));
                String reason = ValidationUtil.trimToNull(req.getParameter("reason"));
                String details = ValidationUtil.trimToNull(req.getParameter("details"));

                if ((listingId == null && userId == null) || reason == null) {
                    throw new ServiceException(400, "Please specify a reason for your report.");
                }
                Report r = new Report();
                r.setReporterId(me.getId());
                r.setReportedListingId(listingId);
                r.setReportedUserId(userId);
                r.setReason(reason.length() > 100 ? reason.substring(0, 100) : reason);
                r.setDetails(details != null && details.length() > 800 ? details.substring(0, 800) : details);
                reportDAO.create(r);

                SessionUtil.setFlashSuccess(req, "Report submitted. Our campus moderation team will review it promptly.");
                resp.sendRedirect(req.getContextPath() + (listingId != null ? "/listing?id=" + listingId : "/marketplace"));
            }
        } catch (Exception e) {
            handleError(req, resp, e, "/transactions");
        }
    }
}

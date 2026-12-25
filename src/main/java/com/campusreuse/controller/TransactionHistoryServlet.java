package com.campusreuse.controller;

import com.campusreuse.dao.ReviewDAO;
import com.campusreuse.dao.TransactionDAO;
import com.campusreuse.model.Transaction;
import com.campusreuse.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/transactions"})
public class TransactionHistoryServlet extends BaseServlet {
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User me = requireCurrentUser(req);
            List<Transaction> txList = transactionDAO.findForUser(me.getId());
            for (Transaction t : txList) {
                t.setReviewedByCurrentUser(reviewDAO.existsForTransactionAndReviewer(t.getId(), me.getId()));
            }
            req.setAttribute("transactions", txList);
            req.setAttribute("pageTitle", "Transaction History — Campus Reuse");
            render(req, resp, "transactions/history.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/dashboard");
        }
    }
}

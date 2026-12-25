package com.campusreuse.controller;

import com.campusreuse.dao.CategoryDAO;
import com.campusreuse.dao.ListingDAO;
import com.campusreuse.dao.TransactionDAO;
import com.campusreuse.dao.UserDAO;
import com.campusreuse.model.Enums;
import com.campusreuse.model.ListingFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"", "/home"})
public class HomeServlet extends BaseServlet {
    private final ListingDAO listingDAO = new ListingDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final UserDAO userDAO = new UserDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            ListingFilter recentFilter = new ListingFilter();
            recentFilter.setLimit(8);
            recentFilter.setIncludeUnavailable(false);

            req.setAttribute("recentListings", listingDAO.search(recentFilter));
            req.setAttribute("categories", categoryDAO.findAllActiveWithCounts());
            req.setAttribute("verifiedStudentCount", userDAO.countByStatus(Enums.AccountStatus.VERIFIED));
            req.setAttribute("availableListingCount", listingDAO.countByStatus(Enums.ListingStatus.AVAILABLE));
            req.setAttribute("completedReuseCount", transactionDAO.countCompleted());
            req.setAttribute("pageTitle", "Campus Reuse — Give It Another Life. Keep It Within Campus.");
            render(req, resp, "home.jsp");
        } catch (SQLException e) {
            log.error("Failed to load landing page", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}

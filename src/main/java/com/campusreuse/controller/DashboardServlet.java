package com.campusreuse.controller;

import com.campusreuse.dao.*;
import com.campusreuse.model.Enums;
import com.campusreuse.model.Listing;
import com.campusreuse.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/dashboard"})
public class DashboardServlet extends BaseServlet {
    private final ListingDAO listingDAO = new ListingDAO();
    private final TransactionRequestDAO txReqDAO = new TransactionRequestDAO();
    private final RentalRequestDAO rentalReqDAO = new RentalRequestDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final SavedListingDAO savedDAO = new SavedListingDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = requireCurrentUser(req);
            List<Listing> allMine = listingDAO.findBySellerId(user.getId(), null);

            List<Listing> activeListings = allMine.stream()
                    .filter(l -> l.getStatus() == Enums.ListingStatus.AVAILABLE || l.getStatus() == Enums.ListingStatus.RESERVED).toList();
            List<Listing> soldListings = allMine.stream()
                    .filter(l -> l.getStatus() == Enums.ListingStatus.SOLD).toList();
            List<Listing> rentalListings = allMine.stream()
                    .filter(l -> l.getListingType() == Enums.ListingType.RENT).toList();
            List<Listing> giveawayListings = allMine.stream()
                    .filter(l -> l.getListingType() == Enums.ListingType.GIVEAWAY).toList();

            var incomingRequests = txReqDAO.findIncomingForOwner(user.getId());
            var outgoingRequests = txReqDAO.findOutgoingForRequester(user.getId());
            var incomingRentals = rentalReqDAO.findIncomingForOwner(user.getId());
            var outgoingRentals = rentalReqDAO.findOutgoingForRenter(user.getId());
            var transactions = transactionDAO.findForUser(user.getId());
            var savedListings = savedDAO.findSavedByUser(user.getId());
            var recentNotifs = notificationDAO.findByUser(user.getId(), 5);

            long activeRentalsCount = incomingRentals.stream().filter(r -> r.getStatus() == Enums.RentalRequestStatus.ACTIVE).count()
                    + outgoingRentals.stream().filter(r -> r.getStatus() == Enums.RentalRequestStatus.ACTIVE).count();
            long pendingIncomingCount = incomingRequests.stream().filter(r -> r.getStatus() == Enums.TransactionRequestStatus.PENDING).count()
                    + incomingRentals.stream().filter(r -> r.getStatus() == Enums.RentalRequestStatus.PENDING).count();

            req.setAttribute("activeListings", activeListings);
            req.setAttribute("soldListings", soldListings);
            req.setAttribute("rentalListings", rentalListings);
            req.setAttribute("giveawayListings", giveawayListings);
            req.setAttribute("incomingRequests", incomingRequests);
            req.setAttribute("outgoingRequests", outgoingRequests);
            req.setAttribute("incomingRentals", incomingRentals);
            req.setAttribute("outgoingRentals", outgoingRentals);
            req.setAttribute("transactions", transactions);
            req.setAttribute("savedListings", savedListings);
            req.setAttribute("recentNotifications", recentNotifs);
            req.setAttribute("activeRentalsCount", activeRentalsCount);
            req.setAttribute("pendingIncomingCount", pendingIncomingCount);
            req.setAttribute("pageTitle", "Student Dashboard — Campus Reuse");
            render(req, resp, "dashboard/index.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/");
        }
    }
}

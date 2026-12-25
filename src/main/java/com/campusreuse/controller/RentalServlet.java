package com.campusreuse.controller;

import com.campusreuse.dao.RentalRequestDAO;
import com.campusreuse.model.Enums;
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
import java.time.LocalDate;

@WebServlet(urlPatterns = {"/rentals", "/rentals/create", "/rentals/respond", "/rentals/complete"})
public class RentalServlet extends BaseServlet {
    private final RentalRequestDAO rentalDAO = new RentalRequestDAO();
    private final TransactionService transactionService = new TransactionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = requireCurrentUser(req);
            req.setAttribute("incomingRentals", rentalDAO.findIncomingForOwner(user.getId()));
            req.setAttribute("outgoingRentals", rentalDAO.findOutgoingForRenter(user.getId()));
            req.setAttribute("pageTitle", "Rental Management — Campus Reuse");
            render(req, resp, "rentals/manage.jsp");
        } catch (Exception e) {
            handleError(req, resp, e, "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String fallback = "/rentals";
        try {
            User user = requireCurrentUser(req);
            switch (path) {
                case "/rentals/create" -> {
                    Long listingId = ValidationUtil.parsePositiveLong(req.getParameter("listingId"));
                    if (listingId == null) throw new ServiceException(400, "Invalid listing ID.");
                    fallback = "/listing?id=" + listingId;
                    String durRaw = ValidationUtil.trimToNull(req.getParameter("durationType"));
                    Enums.RentalDurationType durType = durRaw != null
                            ? Enums.RentalDurationType.valueOf(durRaw.toUpperCase())
                            : null;
                    Integer count = ValidationUtil.parsePositiveInt(req.getParameter("durationCount"));
                    LocalDate start = ValidationUtil.parseDate(req.getParameter("startDate"));
                    LocalDate expectedReturn = ValidationUtil.parseDate(req.getParameter("expectedReturnDate"));

                    transactionService.createRentalRequest(user.getId(), listingId, durType,
                            count != null ? count : 1, start, expectedReturn, req.getParameter("message"));
                    SessionUtil.setFlashSuccess(req, "Rental request submitted! The owner will review your dates shortly.");
                    resp.sendRedirect(req.getContextPath() + "/rentals");
                }
                case "/rentals/respond" -> {
                    Long id = ValidationUtil.parsePositiveLong(req.getParameter("rentalRequestId"));
                    String decision = req.getParameter("decision");
                    if (id == null || decision == null) throw new ServiceException(400, "Invalid rental decision.");
                    boolean approve = "approve".equalsIgnoreCase(decision);
                    transactionService.respondToRentalRequest(user.getId(), id, approve, req.getParameter("ownerResponse"));
                    SessionUtil.setFlashSuccess(req, approve
                            ? "Rental approved! Listing is now locked as RENTED for the active period."
                            : "Rental request declined.");
                    resp.sendRedirect(req.getContextPath() + "/rentals");
                }
                case "/rentals/complete" -> {
                    Long id = ValidationUtil.parsePositiveLong(req.getParameter("rentalRequestId"));
                    if (id == null) throw new ServiceException(400, "Invalid rental ID.");
                    transactionService.completeRental(user.getId(), id, req.getParameter("returnNotes"));
                    SessionUtil.setFlashSuccess(req, "Rental marked returned & completed! Your item is now AVAILABLE again.");
                    resp.sendRedirect(req.getContextPath() + "/rentals");
                }
                default -> resp.sendError(404);
            }
        } catch (Exception e) {
            handleError(req, resp, e, fallback);
        }
    }
}

package com.campusreuse.service;

import com.campusreuse.config.AppConfig;
import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.dao.*;
import com.campusreuse.model.*;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * ACID transactional workflow engine for SELL, RENT, and GIVEAWAY transactions.
 * Uses pessimistic row locking (SELECT ... FOR UPDATE) and conditional status transitions
 * to guarantee zero double-selling, double-claiming, or overlapping rentals under concurrency.
 */
public class TransactionService {
    private final ListingDAO listingDAO = new ListingDAO();
    private final ListingImageDAO listingImageDAO = new ListingImageDAO();
    private final TransactionRequestDAO txReqDAO = new TransactionRequestDAO();
    private final RentalRequestDAO rentalReqDAO = new RentalRequestDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final ListingService listingService = new ListingService();

    // =========================================================================
    // SELL & GIVEAWAY REQUEST WORKFLOWS
    // =========================================================================

    public TransactionRequest createPurchaseOrClaimRequest(long requesterId, long listingId,
                                                           BigDecimal offeredPrice, String message) throws SQLException {
        User requester = listingService.requireVerifiedStudent(requesterId);

        return DatabaseConfig.inTransaction(conn -> {
            // Release any expired reservations first before checking availability
            listingDAO.releaseExpiredReservations(conn);

            Listing listing = listingDAO.findByIdForUpdate(conn, listingId)
                    .orElseThrow(() -> new ServiceException(404, "Listing not found."));

            if (listing.getSellerId() == requester.getId()) {
                throw new ServiceException(400, "You cannot submit a request on your own listing.");
            }
            if (listing.getListingType() == Enums.ListingType.RENT) {
                throw new ServiceException(400, "Please use the Rental Request form for rental listings.");
            }
            if (listing.getStatus() != Enums.ListingStatus.AVAILABLE) {
                throw new ServiceException(409, "This item is currently " + listing.getStatus().getLabel() + " and cannot accept new requests.");
            }
            if (listing.isDemo() || listingImageDAO.findByListingId(listingId).isEmpty()) {
                throw new ServiceException(409, "Purchase/claim requests are only enabled for uploaded student products with verified photos.");
            }
            if (txReqDAO.hasActiveRequestFromUser(conn, listingId, requester.getId())) {
                throw new ServiceException(409, "You already have an active request for this listing.");
            }

            Enums.TransactionRequestType reqType = listing.getListingType() == Enums.ListingType.SELL
                    ? Enums.TransactionRequestType.BUY
                    : Enums.TransactionRequestType.GIVEAWAY_CLAIM;

            TransactionRequest tr = new TransactionRequest();
            tr.setListingId(listingId);
            tr.setRequesterId(requester.getId());
            tr.setOwnerId(listing.getSellerId());
            tr.setRequestType(reqType);
            tr.setOfferedPrice(reqType == Enums.TransactionRequestType.BUY
                    ? (offeredPrice != null && offeredPrice.compareTo(BigDecimal.ZERO) > 0 ? offeredPrice : listing.getPrice())
                    : BigDecimal.ZERO);
            tr.setMessage(message != null ? message.trim() : "");
            tr.setStatus(Enums.TransactionRequestStatus.PENDING);

            txReqDAO.create(conn, tr);

            String notifTitle = reqType == Enums.TransactionRequestType.BUY
                    ? "New Purchase Request" : "New Giveaway Claim Request";
            notificationDAO.create(conn, listing.getSellerId(), "TRANSACTION_REQUEST",
                    notifTitle,
                    requester.getFullName() + " requested \"" + listing.getTitle() + "\".",
                    "/requests");

            return tr;
        });
    }

    /**
     * Owner accepts or rejects a pending BUY or GIVEAWAY_CLAIM request.
     * Accepting atomically reserves the listing (AVAILABLE -> RESERVED) with a timeout
     * and prevents any competing student from reserving or buying the same item.
     */
    public void respondToTransactionRequest(long ownerId, long requestId, boolean accept, String ownerResponse) throws SQLException {
        DatabaseConfig.inTransaction(conn -> {
            listingDAO.releaseExpiredReservations(conn);

            TransactionRequest tr = txReqDAO.findByIdForUpdate(conn, requestId)
                    .orElseThrow(() -> new ServiceException(404, "Request not found."));

            if (tr.getOwnerId() != ownerId) {
                throw new ServiceException(403, "Only the listing owner can respond to this request.");
            }
            if (tr.getStatus() != Enums.TransactionRequestStatus.PENDING) {
                throw new ServiceException(409, "This request is no longer pending.");
            }

            Listing listing = listingDAO.findByIdForUpdate(conn, tr.getListingId())
                    .orElseThrow(() -> new ServiceException(404, "Listing not found."));

            if (!accept) {
                txReqDAO.updateStatus(conn, requestId, Enums.TransactionRequestStatus.REJECTED, ownerResponse, null);
                notificationDAO.create(conn, tr.getRequesterId(), "REQUEST_REJECTED",
                        "Request Declined",
                        "Your request for \"" + listing.getTitle() + "\" was declined by the owner.",
                        "/requests");
                return null;
            }

            // Conditional atomic reservation: fails if another concurrent tx already reserved/sold it
            Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + AppConfig.getReservationTimeoutHours() * 3600_000L);
            boolean reserved = listingDAO.reserveIfAvailable(conn, listing.getId(), tr.getRequesterId(), expiresAt);
            if (!reserved) {
                throw new ServiceException(409, "Item is no longer available (current status: " + listing.getStatus().getLabel() + ").");
            }

            txReqDAO.updateStatus(conn, requestId, Enums.TransactionRequestStatus.ACCEPTED, ownerResponse, expiresAt);
            txReqDAO.rejectOtherPendingForListing(conn, listing.getId(), requestId,
                    "Item was reserved for another student.");

            Transaction tx = new Transaction();
            tx.setListingId(listing.getId());
            tx.setSellerId(ownerId);
            tx.setBuyerId(tr.getRequesterId());
            tx.setTransactionType(listing.getListingType());
            tx.setTransactionRequestId(requestId);
            tx.setAmount(tr.getOfferedPrice() != null ? tr.getOfferedPrice() : listing.getPrice());
            tx.setStatus(Enums.TransactionStatus.RESERVED);
            tx.setHandoverNotes("Reserved until campus handover.");
            transactionDAO.create(conn, tx);

            notificationDAO.create(conn, tr.getRequesterId(), "REQUEST_ACCEPTED",
                    "Item Reserved for You!",
                    "Your request for \"" + listing.getTitle() + "\" was accepted. Coordinate pickup within "
                            + AppConfig.getReservationTimeoutHours() + " hours.",
                    "/requests");
            return null;
        });
    }

    /**
     * Completes a reserved SELL or GIVEAWAY transaction:
     * - SELL -> automatically marks listing SOLD
     * - GIVEAWAY -> automatically marks listing GIVEN_AWAY
     */
    public void completeTransactionRequest(long ownerId, long requestId, String handoverNotes) throws SQLException {
        DatabaseConfig.inTransaction(conn -> {
            TransactionRequest tr = txReqDAO.findByIdForUpdate(conn, requestId)
                    .orElseThrow(() -> new ServiceException(404, "Request not found."));
            if (tr.getOwnerId() != ownerId) {
                throw new ServiceException(403, "Only the listing owner can confirm handover completion.");
            }
            if (tr.getStatus() != Enums.TransactionRequestStatus.ACCEPTED) {
                throw new ServiceException(409, "Only accepted/reserved requests can be completed.");
            }

            Listing listing = listingDAO.findByIdForUpdate(conn, tr.getListingId())
                    .orElseThrow(() -> new ServiceException(404, "Listing not found."));

            Enums.ListingStatus finalStatus = listing.getListingType() == Enums.ListingType.SELL
                    ? Enums.ListingStatus.SOLD
                    : Enums.ListingStatus.GIVEN_AWAY;

            boolean updated = listingDAO.transitionStatus(conn, listing.getId(),
                    Enums.ListingStatus.RESERVED, finalStatus, true);
            if (!updated) {
                throw new ServiceException(409, "Listing reservation has expired or is no longer active.");
            }

            txReqDAO.updateStatus(conn, requestId, Enums.TransactionRequestStatus.COMPLETED, handoverNotes, null);
            transactionDAO.completeByTransactionRequest(conn, requestId,
                    handoverNotes != null && !handoverNotes.isBlank() ? handoverNotes : "Completed on campus.");

            notificationDAO.create(conn, tr.getRequesterId(), "TRANSACTION_COMPLETED",
                    finalStatus == Enums.ListingStatus.SOLD ? "Purchase Completed" : "Giveaway Handover Completed",
                    "The handover for \"" + listing.getTitle() + "\" is complete. You can now leave a review!",
                    "/transactions");
            return null;
        });
    }

    /**
     * Releases a reservation if the deal falls through before handover.
     */
    public void cancelAcceptedTransactionRequest(long actorUserId, long requestId, String reason) throws SQLException {
        DatabaseConfig.inTransaction(conn -> {
            TransactionRequest tr = txReqDAO.findByIdForUpdate(conn, requestId)
                    .orElseThrow(() -> new ServiceException(404, "Request not found."));
            if (tr.getOwnerId() != actorUserId && tr.getRequesterId() != actorUserId) {
                throw new ServiceException(403, "Unauthorized.");
            }
            if (tr.getStatus() != Enums.TransactionRequestStatus.ACCEPTED && tr.getStatus() != Enums.TransactionRequestStatus.PENDING) {
                throw new ServiceException(409, "This request cannot be cancelled.");
            }

            boolean wasAccepted = tr.getStatus() == Enums.TransactionRequestStatus.ACCEPTED;
            txReqDAO.updateStatus(conn, requestId, Enums.TransactionRequestStatus.CANCELLED, reason, null);
            if (wasAccepted) {
                listingDAO.transitionStatus(conn, tr.getListingId(), Enums.ListingStatus.RESERVED, Enums.ListingStatus.AVAILABLE, true);
                transactionDAO.cancelByTransactionRequest(conn, requestId, reason);
            }
            return null;
        });
    }

    // =========================================================================
    // RENT WORKFLOW
    // =========================================================================

    public RentalRequest createRentalRequest(long renterId, long listingId,
                                             Enums.RentalDurationType durationType, int durationCount,
                                             LocalDate startDate, LocalDate expectedReturnDate,
                                             String message) throws SQLException {
        User renter = listingService.requireVerifiedStudent(renterId);

        if (startDate == null || expectedReturnDate == null) {
            throw new ServiceException(400, "Rental start date and expected return date are required.");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new ServiceException(400, "Rental start date cannot be in the past.");
        }
        if (expectedReturnDate.isBefore(startDate)) {
            throw new ServiceException(400, "Expected return date must be on or after the start date.");
        }
        if (durationCount < 1 || durationCount > 365) {
            throw new ServiceException(400, "Rental duration count must be between 1 and 365.");
        }

        return DatabaseConfig.inTransaction(conn -> {
            Listing listing = listingDAO.findByIdForUpdate(conn, listingId)
                    .orElseThrow(() -> new ServiceException(404, "Listing not found."));

            if (listing.getSellerId() == renter.getId()) {
                throw new ServiceException(400, "You cannot rent your own item.");
            }
            if (listing.getListingType() != Enums.ListingType.RENT) {
                throw new ServiceException(400, "This item is not listed for rent.");
            }
            if (listing.getStatus() != Enums.ListingStatus.AVAILABLE || rentalReqDAO.hasActiveRentalForListing(conn, listingId)) {
                throw new ServiceException(409, "This rental item is currently unavailable.");
            }
            if (listing.isDemo() || listingImageDAO.findByListingId(listingId).isEmpty()) {
                throw new ServiceException(409, "Rental requests are only enabled for uploaded student products with verified photos.");
            }
            if (rentalReqDAO.hasPendingRequestFromRenter(conn, listingId, renter.getId())) {
                throw new ServiceException(409, "You already have an active or pending rental request for this item.");
            }

            Enums.RentalDurationType effectiveDur = durationType != null ? durationType : listing.getRentalDurationType();
            BigDecimal totalPrice = listing.getPrice().multiply(BigDecimal.valueOf(durationCount));
            BigDecimal deposit = listing.getSecurityDeposit() != null ? listing.getSecurityDeposit() : BigDecimal.ZERO;

            RentalRequest rr = new RentalRequest();
            rr.setListingId(listingId);
            rr.setRenterId(renter.getId());
            rr.setOwnerId(listing.getSellerId());
            rr.setDurationType(effectiveDur);
            rr.setDurationCount(durationCount);
            rr.setStartDate(Date.valueOf(startDate));
            rr.setExpectedReturnDate(Date.valueOf(expectedReturnDate));
            rr.setAgreedRentalPrice(totalPrice);
            rr.setSecurityDeposit(deposit);
            rr.setMessage(message != null ? message.trim() : "");
            rr.setStatus(Enums.RentalRequestStatus.PENDING);

            rentalReqDAO.create(conn, rr);

            notificationDAO.create(conn, listing.getSellerId(), "RENTAL_REQUEST",
                    "New Rental Request",
                    renter.getFullName() + " requested to rent \"" + listing.getTitle() + "\" from "
                            + startDate + " to " + expectedReturnDate + ".",
                    "/rentals");
            return rr;
        });
    }

    /**
     * Owner approves or rejects a rental request.
     * Approval atomically locks the listing into RENTED status for the rental period.
     */
    public void respondToRentalRequest(long ownerId, long rentalRequestId, boolean approve, String ownerResponse) throws SQLException {
        DatabaseConfig.inTransaction(conn -> {
            RentalRequest rr = rentalReqDAO.findByIdForUpdate(conn, rentalRequestId)
                    .orElseThrow(() -> new ServiceException(404, "Rental request not found."));
            if (rr.getOwnerId() != ownerId) {
                throw new ServiceException(403, "Only the listing owner can approve or reject rental requests.");
            }
            if (rr.getStatus() != Enums.RentalRequestStatus.PENDING) {
                throw new ServiceException(409, "This rental request has already been processed.");
            }

            Listing listing = listingDAO.findByIdForUpdate(conn, rr.getListingId())
                    .orElseThrow(() -> new ServiceException(404, "Listing not found."));

            if (!approve) {
                rentalReqDAO.updateStatus(conn, rentalRequestId, Enums.RentalRequestStatus.REJECTED, ownerResponse, null);
                notificationDAO.create(conn, rr.getRenterId(), "RENTAL_REJECTED",
                        "Rental Request Declined",
                        "Your rental request for \"" + listing.getTitle() + "\" was declined.",
                        "/rentals");
                return null;
            }

            if (listing.getStatus() != Enums.ListingStatus.AVAILABLE || rentalReqDAO.hasActiveRentalForListing(conn, listing.getId())) {
                throw new ServiceException(409, "Item is already rented or unavailable.");
            }

            boolean transitioned = listingDAO.transitionStatus(conn, listing.getId(),
                    Enums.ListingStatus.AVAILABLE, Enums.ListingStatus.RENTED, true);
            if (!transitioned) {
                throw new ServiceException(409, "Could not lock item for rental.");
            }

            rentalReqDAO.updateStatus(conn, rentalRequestId, Enums.RentalRequestStatus.ACTIVE, ownerResponse, null);
            rentalReqDAO.rejectOtherPendingForListing(conn, listing.getId(), rentalRequestId,
                    "Item was rented to another student.");

            Transaction tx = new Transaction();
            tx.setListingId(listing.getId());
            tx.setSellerId(ownerId);
            tx.setBuyerId(rr.getRenterId());
            tx.setTransactionType(Enums.ListingType.RENT);
            tx.setRentalRequestId(rentalRequestId);
            tx.setAmount(rr.getAgreedRentalPrice());
            tx.setSecurityDeposit(rr.getSecurityDeposit());
            tx.setStatus(Enums.TransactionStatus.ACTIVE);
            tx.setHandoverNotes("Active rental: " + rr.getStartDate() + " to " + rr.getExpectedReturnDate());
            transactionDAO.create(conn, tx);

            notificationDAO.create(conn, rr.getRenterId(), "RENTAL_APPROVED",
                    "Rental Approved!",
                    "Your rental for \"" + listing.getTitle() + "\" is active (" + rr.getStartDate() + " to " + rr.getExpectedReturnDate() + ").",
                    "/rentals");
            return null;
        });
    }

    /**
     * Owner marks an active rental as returned/completed -> returns listing to AVAILABLE.
     */
    public void completeRental(long ownerId, long rentalRequestId, String returnNotes) throws SQLException {
        DatabaseConfig.inTransaction(conn -> {
            RentalRequest rr = rentalReqDAO.findByIdForUpdate(conn, rentalRequestId)
                    .orElseThrow(() -> new ServiceException(404, "Rental record not found."));
            if (rr.getOwnerId() != ownerId) {
                throw new ServiceException(403, "Only the listing owner can confirm rental return.");
            }
            if (rr.getStatus() != Enums.RentalRequestStatus.ACTIVE && rr.getStatus() != Enums.RentalRequestStatus.APPROVED) {
                throw new ServiceException(409, "This rental is not currently active.");
            }

            Listing listing = listingDAO.findByIdForUpdate(conn, rr.getListingId())
                    .orElseThrow(() -> new ServiceException(404, "Listing not found."));

            rentalReqDAO.updateStatus(conn, rentalRequestId, Enums.RentalRequestStatus.COMPLETED,
                    returnNotes, Date.valueOf(LocalDate.now()));

            listingDAO.transitionStatus(conn, listing.getId(), Enums.ListingStatus.RENTED, Enums.ListingStatus.AVAILABLE, true);
            transactionDAO.completeByRentalRequest(conn, rentalRequestId,
                    returnNotes != null && !returnNotes.isBlank() ? returnNotes : "Item returned in good condition.");

            notificationDAO.create(conn, rr.getRenterId(), "RENTAL_COMPLETED",
                    "Rental Completed",
                    "Your rental of \"" + listing.getTitle() + "\" has been marked returned. Leave a review!",
                    "/transactions");
            return null;
        });
    }

    public int releaseExpiredReservations() throws SQLException {
        return DatabaseConfig.inTransaction(listingDAO::releaseExpiredReservations);
    }
}

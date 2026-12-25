<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-4">
    <div class="container">
        <div class="row g-4">
            <div class="col-lg-3">
                <jsp:include page="/WEB-INF/views/fragments/sidebar-dashboard.jsp">
                    <jsp:param name="active" value="rentals"/>
                </jsp:include>
            </div>
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <h1 class="h3 mb-1">Rental Management</h1>
                <p class="small text-muted mb-4">Approve rental dates, track active campus rentals, and confirm returns to unlock items back to Available.</p>

                <h2 class="h5 mb-3">Incoming Rental Requests (Your Items)</h2>
                <c:choose>
                    <c:when test="${not empty incomingRentals}">
                        <div class="d-grid gap-3 mb-5">
                            <c:forEach var="r" items="${incomingRentals}">
                                <div class="cr-card p-3">
                                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                                        <div>
                                            <a href="${pageContext.request.contextPath}/listing?id=${r.listingId}" class="fw-bold"><c:out value="${r.listingTitle}"/></a>
                                            <div class="small text-muted">
                                                Renter: <a href="${pageContext.request.contextPath}/profile?id=${r.renterId}" class="text-decoration-underline"><c:out value="${r.renterName}"/></a>
                                                &bull; Period: <strong><c:out value="${r.startDate}"/> to <c:out value="${r.expectedReturnDate}"/></strong>
                                                &bull; Total: ₹<fmt:formatNumber value="${r.agreedRentalPrice}" maxFractionDigits="0"/>
                                                <c:if test="${r.securityDeposit > 0}"> (Deposit: ₹<fmt:formatNumber value="${r.securityDeposit}" maxFractionDigits="0"/>)</c:if>
                                            </div>
                                            <c:if test="${not empty r.message}">
                                                <div class="small mt-1">"<c:out value="${r.message}"/>"</div>
                                            </c:if>
                                        </div>
                                        <span class="cr-badge ${r.status.name() == 'ACTIVE' ? 'cr-badge-verified' : (r.status.name() == 'PENDING' ? 'cr-badge-pending' : 'cr-badge-muted')}">
                                            <c:out value="${r.status.label}"/>
                                        </span>
                                    </div>
                                    <div class="mt-3 d-flex flex-wrap gap-2">
                                        <c:if test="${r.status.name() == 'PENDING'}">
                                            <form method="post" action="${pageContext.request.contextPath}/rentals/respond" class="d-inline" data-guard-submit>
                                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                <input type="hidden" name="rentalRequestId" value="${r.id}">
                                                <input type="hidden" name="decision" value="approve">
                                                <button type="submit" class="btn btn-cr-primary btn-sm">Approve &amp; Mark Rented</button>
                                            </form>
                                            <form method="post" action="${pageContext.request.contextPath}/rentals/respond" class="d-inline" data-guard-submit>
                                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                <input type="hidden" name="rentalRequestId" value="${r.id}">
                                                <input type="hidden" name="decision" value="reject">
                                                <button type="submit" class="btn btn-outline-danger btn-sm">Decline</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${r.status.name() == 'ACTIVE'}">
                                            <form method="post" action="${pageContext.request.contextPath}/rentals/complete" class="d-inline-flex gap-2 align-items-center" data-guard-submit>
                                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                <input type="hidden" name="rentalRequestId" value="${r.id}">
                                                <input type="text" name="returnNotes" class="form-control form-control-sm" placeholder="Return condition notes" style="max-width:220px;">
                                                <button type="submit" class="btn btn-cr-cta btn-sm">Confirm Item Returned</button>
                                            </form>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/messages?peer=${r.renterId}&listing=${r.listingId}" class="btn btn-outline-secondary btn-sm">Message Renter</a>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise><div class="cr-card p-4 small text-muted mb-5">No incoming rental requests yet.</div></c:otherwise>
                </c:choose>

                <h2 class="h5 mb-3">My Outgoing Rental Requests</h2>
                <c:choose>
                    <c:when test="${not empty outgoingRentals}">
                        <div class="d-grid gap-3">
                            <c:forEach var="r" items="${outgoingRentals}">
                                <div class="cr-card p-3 d-flex justify-content-between align-items-center flex-wrap gap-2">
                                    <div>
                                        <a href="${pageContext.request.contextPath}/listing?id=${r.listingId}" class="fw-bold"><c:out value="${r.listingTitle}"/></a>
                                        <div class="small text-muted">
                                            Owner: <c:out value="${r.ownerName}"/> &bull; <c:out value="${r.startDate}"/> to <c:out value="${r.expectedReturnDate}"/> &bull; ₹<fmt:formatNumber value="${r.agreedRentalPrice}" maxFractionDigits="0"/>
                                        </div>
                                    </div>
                                    <div class="d-flex align-items-center gap-2">
                                        <span class="cr-badge cr-badge-muted"><c:out value="${r.status.label}"/></span>
                                        <a href="${pageContext.request.contextPath}/messages?peer=${r.ownerId}&listing=${r.listingId}" class="btn btn-outline-secondary btn-sm">Message Owner</a>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise><div class="cr-card p-4 small text-muted">You haven't requested any rentals yet.</div></c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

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
                    <jsp:param name="active" value="requests"/>
                </jsp:include>
            </div>
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <h1 class="h3 mb-1">Purchase &amp; Giveaway Requests</h1>
                <p class="small text-muted mb-4">Accepting a request reserves the item for 24 hours and blocks conflicting offers. Confirm handover to mark items Sold or Given Away.</p>

                <h2 class="h5 mb-3">Incoming Requests (For Your Listings)</h2>
                <c:choose>
                    <c:when test="${not empty incomingRequests}">
                        <div class="d-grid gap-3 mb-5">
                            <c:forEach var="r" items="${incomingRequests}">
                                <div class="cr-card p-3">
                                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                                        <div>
                                            <a href="${pageContext.request.contextPath}/listing?id=${r.listingId}" class="fw-bold"><c:out value="${r.listingTitle}"/></a>
                                            <span class="cr-badge cr-badge-muted ms-1"><c:out value="${r.requestType.label}"/></span>
                                            <div class="small text-muted mt-1">
                                                From: <a href="${pageContext.request.contextPath}/profile?id=${r.requesterId}" class="text-decoration-underline"><c:out value="${r.requesterName}"/></a>
                                                <c:if test="${r.requestType.name() == 'BUY'}"> &bull; Offered: <strong>₹<fmt:formatNumber value="${r.offeredPrice}" maxFractionDigits="0"/></strong></c:if>
                                            </div>
                                            <c:if test="${not empty r.message}">
                                                <div class="small mt-1">"<c:out value="${r.message}"/>"</div>
                                            </c:if>
                                        </div>
                                        <span class="cr-badge ${r.status.name() == 'ACCEPTED' ? 'cr-badge-pending' : (r.status.name() == 'COMPLETED' ? 'cr-badge-verified' : 'cr-badge-muted')}">
                                            <c:out value="${r.status.label}"/>
                                        </span>
                                    </div>
                                    <div class="mt-3 d-flex flex-wrap gap-2">
                                        <c:if test="${r.status.name() == 'PENDING'}">
                                            <form method="post" action="${pageContext.request.contextPath}/requests/respond" class="d-inline" data-guard-submit>
                                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                <input type="hidden" name="requestId" value="${r.id}">
                                                <input type="hidden" name="decision" value="accept">
                                                <button type="submit" class="btn btn-cr-primary btn-sm">Accept &amp; Reserve Item</button>
                                            </form>
                                            <form method="post" action="${pageContext.request.contextPath}/requests/respond" class="d-inline" data-guard-submit>
                                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                <input type="hidden" name="requestId" value="${r.id}">
                                                <input type="hidden" name="decision" value="reject">
                                                <button type="submit" class="btn btn-outline-danger btn-sm">Reject</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${r.status.name() == 'ACCEPTED'}">
                                            <form method="post" action="${pageContext.request.contextPath}/requests/complete" class="d-inline-flex gap-2 align-items-center" data-guard-submit>
                                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                <input type="hidden" name="requestId" value="${r.id}">
                                                <input type="text" name="handoverNotes" class="form-control form-control-sm" placeholder="Handover note (optional)" style="max-width:210px;">
                                                <button type="submit" class="btn btn-cr-cta btn-sm">Confirm Handover Complete</button>
                                            </form>
                                            <form method="post" action="${pageContext.request.contextPath}/requests/cancel" class="d-inline" data-guard-submit>
                                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                <input type="hidden" name="requestId" value="${r.id}">
                                                <button type="submit" class="btn btn-outline-danger btn-sm">Release Reservation</button>
                                            </form>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/messages?peer=${r.requesterId}&listing=${r.listingId}" class="btn btn-outline-secondary btn-sm">Message Student</a>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise><div class="cr-card p-4 small text-muted mb-5">No incoming requests yet.</div></c:otherwise>
                </c:choose>

                <h2 class="h5 mb-3">My Outgoing Requests</h2>
                <c:choose>
                    <c:when test="${not empty outgoingRequests}">
                        <div class="d-grid gap-3">
                            <c:forEach var="r" items="${outgoingRequests}">
                                <div class="cr-card p-3 d-flex justify-content-between align-items-center flex-wrap gap-2">
                                    <div>
                                        <a href="${pageContext.request.contextPath}/listing?id=${r.listingId}" class="fw-bold"><c:out value="${r.listingTitle}"/></a>
                                        <div class="small text-muted">
                                            Owner: <c:out value="${r.ownerName}"/> &bull; <c:out value="${r.requestType.label}"/>
                                            <c:if test="${r.requestType.name() == 'BUY'}"> &bull; ₹<fmt:formatNumber value="${r.offeredPrice}" maxFractionDigits="0"/></c:if>
                                        </div>
                                    </div>
                                    <div class="d-flex align-items-center gap-2">
                                        <span class="cr-badge cr-badge-muted"><c:out value="${r.status.label}"/></span>
                                        <c:if test="${r.status.name() == 'PENDING' or r.status.name() == 'ACCEPTED'}">
                                            <form method="post" action="${pageContext.request.contextPath}/requests/cancel" class="d-inline">
                                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                <input type="hidden" name="requestId" value="${r.id}">
                                                <button type="submit" class="btn btn-outline-danger btn-sm">Cancel</button>
                                            </form>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/messages?peer=${r.ownerId}&listing=${r.listingId}" class="btn btn-outline-secondary btn-sm">Message</a>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise><div class="cr-card p-4 small text-muted">You have not submitted any purchase or giveaway requests yet.</div></c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

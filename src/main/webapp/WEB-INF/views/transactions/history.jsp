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
                    <jsp:param name="active" value="transactions"/>
                </jsp:include>
            </div>
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <h1 class="h3 mb-1">Transaction History</h1>
                <p class="small text-muted mb-4">Complete record of your campus purchases, sales, rentals, and giveaways.</p>

                <c:choose>
                    <c:when test="${not empty transactions}">
                        <div class="d-grid gap-3">
                            <c:forEach var="tx" items="${transactions}">
                                <div class="cr-card p-3">
                                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                                        <div>
                                            <a href="${pageContext.request.contextPath}/listing?id=${tx.listingId}" class="fw-bold"><c:out value="${tx.listingTitle}"/></a>
                                            <span class="cr-badge cr-badge-muted ms-1"><c:out value="${tx.transactionType.label}"/></span>
                                            <div class="small text-muted mt-1">
                                                Seller/Owner: <c:out value="${tx.sellerName}"/> &bull;
                                                Buyer/Recipient: <c:out value="${tx.buyerName}"/> &bull;
                                                Amount: <strong>${tx.transactionType.name() == 'GIVEAWAY' ? 'FREE' : '₹'.concat(tx.amount)}</strong>
                                            </div>
                                            <c:if test="${not empty tx.handoverNotes}">
                                                <div class="small text-muted mt-1"><c:out value="${tx.handoverNotes}"/></div>
                                            </c:if>
                                        </div>
                                        <div class="text-end">
                                            <span class="cr-badge ${tx.status.name() == 'COMPLETED' ? 'cr-badge-verified' : 'cr-badge-pending'}">
                                                <c:out value="${tx.status.label}"/>
                                            </span>
                                            <div class="small text-muted mt-1"><fmt:formatDate value="${tx.createdAt}" pattern="dd MMM yyyy"/></div>
                                        </div>
                                    </div>

                                    <c:if test="${tx.status.name() == 'COMPLETED' and not tx.reviewedByCurrentUser}">
                                        <hr class="my-3">
                                        <form method="post" action="${pageContext.request.contextPath}/reviews/create" class="row g-2 align-items-center" data-guard-submit>
                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="transactionId" value="${tx.id}">
                                            <div class="col-auto">
                                                <select name="rating" class="form-select form-select-sm" required>
                                                    <option value="5">5 ★ Excellent</option>
                                                    <option value="4">4 ★ Good</option>
                                                    <option value="3">3 ★ Fair</option>
                                                    <option value="2">2 ★ Poor</option>
                                                    <option value="1">1 ★ Very Poor</option>
                                                </select>
                                            </div>
                                            <div class="col">
                                                <input type="text" name="comment" class="form-control form-control-sm" maxlength="600"
                                                       placeholder="Share your campus handover experience..." required>
                                            </div>
                                            <div class="col-auto">
                                                <button type="submit" class="btn btn-cr-primary btn-sm">Submit Review</button>
                                            </div>
                                        </form>
                                    </c:if>
                                    <c:if test="${tx.reviewedByCurrentUser}">
                                        <div class="small text-success mt-2"><i class="bi bi-check-circle me-1"></i>You reviewed this transaction.</div>
                                    </c:if>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="cr-card p-5 text-center text-muted">No recorded transactions yet.</div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

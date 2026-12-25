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
                    <jsp:param name="active" value="dashboard"/>
                </jsp:include>
            </div>
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

                <div class="cr-card p-4 mb-4 d-flex justify-content-between align-items-center flex-wrap gap-3">
                    <div>
                        <h1 class="h3 mb-1">Welcome, <c:out value="${currentUser.fullName}"/></h1>
                        <p class="small text-muted mb-0"><c:out value="${currentUser.collegeName}"/> &bull; <c:out value="${currentUser.department}"/> (<c:out value="${currentUser.academicYear}"/>)</p>
                    </div>
                    <c:choose>
                        <c:when test="${currentUser.verified}">
                            <a href="${pageContext.request.contextPath}/listings/create" class="btn btn-cr-cta">
                                <i class="bi bi-plus-lg me-1"></i>List an Item
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/verification" class="btn btn-cr-outline">
                                <i class="bi bi-shield-exclamation me-1"></i>Check Verification Status
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>

                <c:if test="${not currentUser.verified}">
                    <div class="alert cr-alert-warning mb-4">
                        <strong>Student Verification Required:</strong> Your account status is currently
                        <strong><c:out value="${currentUser.accountStatus.label}"/></strong>.
                        Once approved by an administrator, listing creation and trade requests will unlock automatically.
                    </div>
                </c:if>

                <!-- Real Account Statistics -->
                <div class="row g-3 mb-4">
                    <div class="col-6 col-md-3">
                        <div class="cr-card p-3">
                            <div class="cr-stat-num"><c:out value="${activeListings.size()}"/></div>
                            <div class="cr-stat-label">Active Listings</div>
                        </div>
                    </div>
                    <div class="col-6 col-md-3">
                        <div class="cr-card p-3">
                            <div class="cr-stat-num"><c:out value="${pendingIncomingCount}"/></div>
                            <div class="cr-stat-label">Pending Incoming Requests</div>
                        </div>
                    </div>
                    <div class="col-6 col-md-3">
                        <div class="cr-card p-3">
                            <div class="cr-stat-num"><c:out value="${activeRentalsCount}"/></div>
                            <div class="cr-stat-label">Active Rentals</div>
                        </div>
                    </div>
                    <div class="col-6 col-md-3">
                        <div class="cr-card p-3">
                            <div class="cr-stat-num"><c:out value="${soldListings.size()}"/></div>
                            <div class="cr-stat-label">Sold Products</div>
                        </div>
                    </div>
                </div>

                <div class="row g-4">
                    <div class="col-md-6">
                        <div class="cr-card p-3 h-100">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <h2 class="h6 mb-0">Recent Incoming Requests</h2>
                                <a href="${pageContext.request.contextPath}/requests" class="small text-decoration-underline">View All</a>
                            </div>
                            <c:choose>
                                <c:when test="${not empty incomingRequests}">
                                    <c:forEach var="r" items="${incomingRequests}" end="3">
                                        <div class="border-bottom pb-2 mb-2 small">
                                            <div class="d-flex justify-content-between">
                                                <strong><c:out value="${r.listingTitle}"/></strong>
                                                <span class="cr-badge cr-badge-muted"><c:out value="${r.status.label}"/></span>
                                            </div>
                                            <div class="text-muted">From <c:out value="${r.requesterName}"/> &bull; <c:out value="${r.requestType.label}"/></div>
                                        </div>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise><p class="small text-muted mb-0">No incoming buy or giveaway requests yet.</p></c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="col-md-6">
                        <div class="cr-card p-3 h-100">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <h2 class="h6 mb-0">Recent Notifications</h2>
                                <a href="${pageContext.request.contextPath}/notifications" class="small text-decoration-underline">View All</a>
                            </div>
                            <c:choose>
                                <c:when test="${not empty recentNotifications}">
                                    <c:forEach var="n" items="${recentNotifications}">
                                        <div class="border-bottom pb-2 mb-2 small">
                                            <div class="fw-semibold"><c:out value="${n.title}"/></div>
                                            <div class="text-muted"><c:out value="${n.message}"/></div>
                                        </div>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise><p class="small text-muted mb-0">You're all caught up!</p></c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="col-12">
                        <div class="cr-card p-3">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <h2 class="h6 mb-0">Quick Overview</h2>
                                <span class="small text-muted">Saved: ${savedListings.size()} &bull; Rentals Listed: ${rentalListings.size()} &bull; Giveaways Listed: ${giveawayListings.size()} &bull; Total Transactions: ${transactions.size()}</span>
                            </div>
                            <div class="d-flex flex-wrap gap-2">
                                <a href="${pageContext.request.contextPath}/my-listings" class="btn btn-cr-outline btn-sm">Manage Listings</a>
                                <a href="${pageContext.request.contextPath}/rentals" class="btn btn-cr-outline btn-sm">Rental Schedule</a>
                                <a href="${pageContext.request.contextPath}/saved" class="btn btn-cr-outline btn-sm">Saved Products</a>
                                <a href="${pageContext.request.contextPath}/transactions" class="btn btn-cr-outline btn-sm">Transaction Ledger</a>
                                <a href="${pageContext.request.contextPath}/profile/edit" class="btn btn-cr-outline btn-sm">Privacy Settings</a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

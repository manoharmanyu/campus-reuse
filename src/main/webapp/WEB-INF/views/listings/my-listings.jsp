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
                    <jsp:param name="active" value="listings"/>
                </jsp:include>
            </div>
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                    <h1 class="h3 mb-0">My Listings</h1>
                    <a href="${pageContext.request.contextPath}/listings/create" class="btn btn-cr-cta btn-sm">
                        <i class="bi bi-plus-lg me-1"></i>New Listing
                    </a>
                </div>

                <div class="d-flex flex-wrap gap-2 mb-3">
                    <a href="${pageContext.request.contextPath}/my-listings" class="btn btn-sm ${empty selectedStatus ? 'btn-cr-primary' : 'btn-outline-secondary'}">All</a>
                    <a href="${pageContext.request.contextPath}/my-listings?status=AVAILABLE" class="btn btn-sm ${selectedStatus == 'AVAILABLE' ? 'btn-cr-primary' : 'btn-outline-secondary'}">Available</a>
                    <a href="${pageContext.request.contextPath}/my-listings?status=RESERVED" class="btn btn-sm ${selectedStatus == 'RESERVED' ? 'btn-cr-primary' : 'btn-outline-secondary'}">Reserved</a>
                    <a href="${pageContext.request.contextPath}/my-listings?status=RENTED" class="btn btn-sm ${selectedStatus == 'RENTED' ? 'btn-cr-primary' : 'btn-outline-secondary'}">Rented</a>
                    <a href="${pageContext.request.contextPath}/my-listings?status=SOLD" class="btn btn-sm ${selectedStatus == 'SOLD' ? 'btn-cr-primary' : 'btn-outline-secondary'}">Sold</a>
                    <a href="${pageContext.request.contextPath}/my-listings?status=GIVEN_AWAY" class="btn btn-sm ${selectedStatus == 'GIVEN_AWAY' ? 'btn-cr-primary' : 'btn-outline-secondary'}">Given Away</a>
                    <a href="${pageContext.request.contextPath}/my-listings?status=UNAVAILABLE" class="btn btn-sm ${selectedStatus == 'UNAVAILABLE' ? 'btn-cr-primary' : 'btn-outline-secondary'}">Unavailable</a>
                </div>

                <c:choose>
                    <c:when test="${not empty myListings}">
                        <div class="cr-card table-responsive">
                            <table class="table cr-table mb-0">
                                <thead>
                                    <tr>
                                        <th>Item</th>
                                        <th>Type</th>
                                        <th>Price</th>
                                        <th>Status</th>
                                        <th class="text-end">Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="l" items="${myListings}">
                                        <tr>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/listing?id=${l.id}" class="fw-semibold">
                                                    <c:out value="${l.title}"/>
                                                </a>
                                                <div class="small text-muted"><c:out value="${l.categoryName}"/> &bull; <fmt:formatDate value="${l.createdAt}" pattern="dd MMM yyyy"/></div>
                                            </td>
                                            <td><span class="cr-badge cr-badge-muted"><c:out value="${l.listingType.label}"/></span></td>
                                            <td class="fw-semibold"><c:out value="${l.priceDisplay}"/></td>
                                            <td>
                                                <span class="cr-badge ${l.available ? 'cr-badge-verified' : (l.status.name() == 'RESERVED' ? 'cr-badge-pending' : 'cr-badge-error')}">
                                                    <c:out value="${l.status.label}"/>
                                                </span>
                                            </td>
                                            <td class="text-end">
                                                <div class="d-inline-flex gap-1 flex-wrap justify-content-end">
                                                    <c:if test="${l.available}">
                                                        <a href="${pageContext.request.contextPath}/listings/edit?id=${l.id}" class="btn btn-outline-secondary btn-sm">Edit</a>
                                                        <form method="post" action="${pageContext.request.contextPath}/listings/status" class="d-inline">
                                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                            <input type="hidden" name="listingId" value="${l.id}">
                                                            <input type="hidden" name="status" value="UNAVAILABLE">
                                                            <button type="submit" class="btn btn-outline-warning btn-sm">Pause</button>
                                                        </form>
                                                    </c:if>
                                                    <c:if test="${l.status.name() == 'UNAVAILABLE'}">
                                                        <a href="${pageContext.request.contextPath}/listings/edit?id=${l.id}" class="btn btn-outline-secondary btn-sm">Edit</a>
                                                        <form method="post" action="${pageContext.request.contextPath}/listings/status" class="d-inline">
                                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                            <input type="hidden" name="listingId" value="${l.id}">
                                                            <input type="hidden" name="status" value="AVAILABLE">
                                                            <button type="submit" class="btn btn-cr-primary btn-sm">Mark Available</button>
                                                        </form>
                                                    </c:if>
                                                    <c:if test="${l.completedOutcome}">
                                                        <form method="post" action="${pageContext.request.contextPath}/listings/relist" class="d-inline">
                                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                            <input type="hidden" name="listingId" value="${l.id}">
                                                            <button type="submit" class="btn btn-cr-outline btn-sm" title="Create a fresh listing while preserving transaction history">Relist as New</button>
                                                        </form>
                                                    </c:if>
                                                    <c:if test="${l.status.name() != 'RESERVED' and l.status.name() != 'RENTED'}">
                                                        <form method="post" action="${pageContext.request.contextPath}/listings/delete" class="d-inline">
                                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                            <input type="hidden" name="listingId" value="${l.id}">
                                                            <button type="submit" class="btn btn-outline-danger btn-sm">Remove</button>
                                                        </form>
                                                    </c:if>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="cr-card p-5 text-center text-muted">
                            <p class="mb-3">No listings found in this view.</p>
                            <a href="${pageContext.request.contextPath}/listings/create" class="btn btn-cr-primary btn-sm">Create Your First Listing</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

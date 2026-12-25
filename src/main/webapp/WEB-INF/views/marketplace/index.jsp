<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-4">
    <div class="container">
        <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

        <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mb-4">
            <div>
                <h1 class="h2 mb-1">Campus Marketplace</h1>
                <p class="text-muted small mb-0">
                    Showing available items from verified students. Switch modes or open advanced filters to narrow by campus, price, and condition.
                </p>
            </div>
            <div class="d-flex flex-wrap gap-2">
                <a href="${pageContext.request.contextPath}/marketplace" class="btn btn-sm ${empty filter.listingType ? 'btn-cr-primary' : 'btn-cr-outline'}">All Available</a>
                <a href="${pageContext.request.contextPath}/search?type=SELL" class="btn btn-sm ${filter.listingType.name() == 'SELL' ? 'btn-cr-primary' : 'btn-cr-outline'}">Buy / Sell</a>
                <a href="${pageContext.request.contextPath}/search?type=RENT" class="btn btn-sm ${filter.listingType.name() == 'RENT' ? 'btn-cr-primary' : 'btn-cr-outline'}">Rentals</a>
                <a href="${pageContext.request.contextPath}/search?type=GIVEAWAY" class="btn btn-sm ${filter.listingType.name() == 'GIVEAWAY' ? 'btn-cr-primary' : 'btn-cr-outline'}">Free Giveaways</a>
                <a href="${pageContext.request.contextPath}/search" class="btn btn-sm btn-cr-cta"><i class="bi bi-sliders me-1"></i>Filter &amp; Search</a>
            </div>
        </div>

        <!-- Category Quick Bar -->
        <div class="d-flex flex-nowrap overflow-auto gap-2 pb-2 mb-4">
            <a href="${pageContext.request.contextPath}/marketplace"
               class="btn btn-sm flex-shrink-0 ${empty filter.categoryId ? 'btn-cr-primary' : 'btn-outline-secondary'}">All Categories</a>
            <c:forEach var="cat" items="${categories}">
                <a href="${pageContext.request.contextPath}/search?category=${cat.id}"
                   class="btn btn-sm flex-shrink-0 ${filter.categoryId == cat.id ? 'btn-cr-primary' : 'btn-outline-secondary'}">
                    <c:out value="${cat.name}"/> (<c:out value="${cat.activeListingCount}"/>)
                </a>
            </c:forEach>
        </div>

        <c:choose>
            <c:when test="${not empty listings}">
                <div class="row g-3 g-lg-4">
                    <c:forEach var="item" items="${listings}">
                        <div class="col-12 col-sm-6 col-md-4 col-lg-3">
                            <c:set var="cardItem" value="${item}" scope="request"/>
                            <jsp:include page="/WEB-INF/views/fragments/listing-card.jsp"/>
                        </div>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div class="cr-card p-5 text-center">
                    <i class="bi bi-search fs-1 text-muted d-block mb-2"></i>
                    <h2 class="h5">No Available Products Match Right Now</h2>
                    <p class="small text-muted mb-3">Try clearing filters or browse previously listed items.</p>
                    <a href="${pageContext.request.contextPath}/search?includeUnavailable=true" class="btn btn-cr-outline btn-sm">View Previously Listed Items</a>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

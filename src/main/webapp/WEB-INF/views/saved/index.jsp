<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-4">
    <div class="container">
        <div class="row g-4">
            <div class="col-lg-3">
                <jsp:include page="/WEB-INF/views/fragments/sidebar-dashboard.jsp">
                    <jsp:param name="active" value="saved"/>
                </jsp:include>
            </div>
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <h1 class="h3 mb-3">Saved Products</h1>

                <c:choose>
                    <c:when test="${not empty savedListings}">
                        <div class="row g-3">
                            <c:forEach var="item" items="${savedListings}">
                                <div class="col-12 col-sm-6 col-xl-4">
                                    <c:set var="cardItem" value="${item}" scope="request"/>
                                    <jsp:include page="/WEB-INF/views/fragments/listing-card.jsp"/>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="cr-card p-5 text-center text-muted">
                            <i class="bi bi-bookmark fs-1 d-block mb-2"></i>
                            <p class="mb-3">You haven't saved any items yet.</p>
                            <a href="${pageContext.request.contextPath}/marketplace" class="btn btn-cr-primary btn-sm">Explore Marketplace</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Reusable Listing Card (expects request attribute `cardItem`) --%>
<div class="cr-listing-card ${not cardItem.available ? 'is-unavailable' : ''}">
    <a href="${pageContext.request.contextPath}/listing?id=${cardItem.id}" class="cr-listing-thumb d-block">
        <c:choose>
            <c:when test="${not empty cardItem.primaryImagePath}">
                <img src="${pageContext.request.contextPath}${cardItem.primaryImagePath}"
                     alt="<c:out value='${cardItem.title}'/>" loading="lazy">
            </c:when>
            <c:otherwise>
                <img src="${pageContext.request.contextPath}/assets/images/demo/demo-textbooks.jpg"
                     alt="<c:out value='${cardItem.title}'/>" loading="lazy">
            </c:otherwise>
        </c:choose>
        <span class="cr-type-badge cr-type-${cardItem.listingType.name()}">
            <c:choose>
                <c:when test="${cardItem.listingType.name() == 'GIVEAWAY'}">FREE / GIVEAWAY</c:when>
                <c:when test="${cardItem.listingType.name() == 'RENT'}">RENT</c:when>
                <c:otherwise>SELL</c:otherwise>
            </c:choose>
        </span>
        <c:if test="${cardItem.demo}">
            <span class="cr-demo-tag">Sample Listing</span>
        </c:if>
        <c:if test="${not cardItem.available}">
            <span class="cr-status-overlay"><c:out value="${cardItem.status.label}"/></span>
        </c:if>
    </a>
    <div class="p-3 d-flex flex-column flex-grow-1">
        <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
            <span class="cr-price ${cardItem.listingType.name() == 'GIVEAWAY' ? 'cr-price-free' : ''}">
                <c:out value="${cardItem.priceDisplay}"/>
            </span>
            <span class="cr-badge cr-badge-muted"><c:out value="${cardItem.productCondition.label}"/></span>
        </div>
        <h3 class="h6 mb-1 text-truncate">
            <a href="${pageContext.request.contextPath}/listing?id=${cardItem.id}" class="text-decoration-none">
                <c:out value="${cardItem.title}"/>
            </a>
        </h3>
        <div class="small text-muted mb-2 text-truncate">
            <i class="bi bi-tag me-1"></i><c:out value="${cardItem.categoryName}"/>
        </div>
        <div class="mt-auto pt-2 border-top d-flex justify-content-between align-items-center small text-muted">
            <span class="text-truncate" title="<c:out value='${cardItem.locationCampus}, ${cardItem.collegeName}'/>">
                <i class="bi bi-geo-alt me-1"></i><c:out value="${cardItem.locationCampus}"/>
            </span>
            <c:if test="${cardItem.sellerAccountStatus.name() == 'VERIFIED'}">
                <span class="text-success fw-semibold flex-shrink-0 ms-2" title="Verified Student">
                    <i class="bi bi-patch-check-fill"></i>
                </span>
            </c:if>
        </div>
    </div>
</div>

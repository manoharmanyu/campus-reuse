<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-4">
    <div class="container">
        <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

        <div class="cr-card p-4 mb-4">
            <div class="row align-items-center g-3">
                <div class="col-auto">
                    <c:choose>
                        <c:when test="${not empty profile.profilePicturePath}">
                            <img src="${pageContext.request.contextPath}${profile.profilePicturePath}"
                                 alt="<c:out value='${profileUser.fullName}'/>"
                                 class="rounded border" style="width:86px;height:86px;object-fit:cover;">
                        </c:when>
                        <c:otherwise>
                            <div class="rounded d-flex align-items-center justify-content-center fw-bold fs-2"
                                 style="width:86px;height:86px;background:var(--cr-forest);color:var(--cr-yellow);">
                                <c:out value="${profileUser.fullName.substring(0,1)}"/>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="col">
                    <div class="d-flex align-items-center flex-wrap gap-2 mb-1">
                        <h1 class="h3 mb-0"><c:out value="${profileUser.fullName}"/></h1>
                        <c:if test="${profileUser.verified}">
                            <span class="cr-badge cr-badge-verified"><i class="bi bi-patch-check-fill"></i> Verified Student</span>
                        </c:if>
                    </div>
                    <div class="small text-muted">
                        <c:out value="${profileUser.collegeName}"/> &bull;
                        <c:out value="${profileUser.department}"/> (<c:out value="${profileUser.courseDegree}"/>) &bull;
                        <c:out value="${profileUser.academicYear}"/>
                    </div>
                    <div class="small text-muted mt-1">
                        Member since <fmt:formatDate value="${profileUser.createdAt}" pattern="MMMM yyyy"/>
                        <c:if test="${not empty profile.campusLocation}"> &bull; <i class="bi bi-geo-alt"></i> <c:out value="${profile.campusLocation}"/></c:if>
                        <c:if test="${avgRating > 0}">
                            &bull; <i class="bi bi-star-fill text-warning"></i> <fmt:formatNumber value="${avgRating}" maxFractionDigits="1"/>/5 (<c:out value="${reviews.size()}"/> reviews)
                        </c:if>
                    </div>
                    <c:if test="${not empty profile.bio}">
                        <p class="small mt-2 mb-0"><c:out value="${profile.bio}"/></p>
                    </c:if>
                </div>
                <div class="col-md-auto d-flex flex-column gap-2">
                    <c:choose>
                        <c:when test="${isSelf}">
                            <a href="${pageContext.request.contextPath}/profile/edit" class="btn btn-cr-primary btn-sm">Edit Profile &amp; Privacy</a>
                        </c:when>
                        <c:when test="${not empty currentUser}">
                            <a href="${pageContext.request.contextPath}/messages?peer=${profileUser.id}" class="btn btn-cr-primary btn-sm">
                                <i class="bi bi-chat-dots me-1"></i>Send Message
                            </a>
                        </c:when>
                    </c:choose>
                    <div class="small text-muted">
                        <div><strong>Preferred Contact:</strong> <c:out value="${profile.preferredContactMethod.label}"/></div>
                        <c:if test="${canSeeEmail}"><div><i class="bi bi-envelope me-1"></i><c:out value="${profileUser.collegeEmail}"/></div></c:if>
                        <c:if test="${canSeePhone}"><div><i class="bi bi-telephone me-1"></i><c:out value="${profileUser.mobileNumber}"/></div></c:if>
                    </div>
                </div>
            </div>
        </div>

        <!-- Tabs: Active, Sold, Rented, Given Away, Reviews -->
        <ul class="nav nav-tabs mb-4" role="tablist">
            <li class="nav-item"><button class="nav-link active" data-bs-toggle="tab" data-bs-target="#tabActive" type="button">Active Listings (${activeListings.size()})</button></li>
            <li class="nav-item"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabSold" type="button">Sold (${soldListings.size()})</button></li>
            <li class="nav-item"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabRented" type="button">Rented (${rentedListings.size()})</button></li>
            <li class="nav-item"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabGiven" type="button">Given Away (${givenAwayListings.size()})</button></li>
            <li class="nav-item"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabReviews" type="button">Received Reviews (${reviews.size()})</button></li>
        </ul>

        <div class="tab-content">
            <div class="tab-pane fade show active" id="tabActive">
                <div class="row g-3">
                    <c:forEach var="item" items="${activeListings}">
                        <div class="col-12 col-sm-6 col-lg-3">
                            <c:set var="cardItem" value="${item}" scope="request"/>
                            <jsp:include page="/WEB-INF/views/fragments/listing-card.jsp"/>
                        </div>
                    </c:forEach>
                    <c:if test="${empty activeListings}"><p class="text-muted small">No active listings right now.</p></c:if>
                </div>
            </div>
            <div class="tab-pane fade" id="tabSold">
                <div class="row g-3">
                    <c:forEach var="item" items="${soldListings}">
                        <div class="col-12 col-sm-6 col-lg-3">
                            <c:set var="cardItem" value="${item}" scope="request"/>
                            <jsp:include page="/WEB-INF/views/fragments/listing-card.jsp"/>
                        </div>
                    </c:forEach>
                    <c:if test="${empty soldListings}"><p class="text-muted small">No sold items yet.</p></c:if>
                </div>
            </div>
            <div class="tab-pane fade" id="tabRented">
                <div class="row g-3">
                    <c:forEach var="item" items="${rentedListings}">
                        <div class="col-12 col-sm-6 col-lg-3">
                            <c:set var="cardItem" value="${item}" scope="request"/>
                            <jsp:include page="/WEB-INF/views/fragments/listing-card.jsp"/>
                        </div>
                    </c:forEach>
                    <c:if test="${empty rentedListings}"><p class="text-muted small">No currently rented items.</p></c:if>
                </div>
            </div>
            <div class="tab-pane fade" id="tabGiven">
                <div class="row g-3">
                    <c:forEach var="item" items="${givenAwayListings}">
                        <div class="col-12 col-sm-6 col-lg-3">
                            <c:set var="cardItem" value="${item}" scope="request"/>
                            <jsp:include page="/WEB-INF/views/fragments/listing-card.jsp"/>
                        </div>
                    </c:forEach>
                    <c:if test="${empty givenAwayListings}"><p class="text-muted small">No items given away yet.</p></c:if>
                </div>
            </div>
            <div class="tab-pane fade" id="tabReviews">
                <c:choose>
                    <c:when test="${not empty reviews}">
                        <div class="d-grid gap-3">
                            <c:forEach var="rev" items="${reviews}">
                                <div class="cr-card p-3">
                                    <div class="d-flex justify-content-between align-items-center mb-1">
                                        <strong><c:out value="${rev.reviewerName}"/></strong>
                                        <span class="text-warning fw-bold"><c:out value="${rev.rating}"/> / 5 <i class="bi bi-star-fill"></i></span>
                                    </div>
                                    <div class="small text-muted mb-1">For: <c:out value="${rev.listingTitle}"/> &bull; <fmt:formatDate value="${rev.createdAt}" pattern="dd MMM yyyy"/></div>
                                    <p class="small mb-0"><c:out value="${rev.comment}"/></p>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise><p class="text-muted small">No student reviews received yet.</p></c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

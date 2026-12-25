<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <div class="cr-card p-4 p-md-5">
                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-3 mb-4">
                        <div>
                            <h1 class="h3 mb-1">Student Verification Center</h1>
                            <p class="small text-muted mb-0">
                                Verification ensures every listing and transaction on Campus Reuse belongs to a real college student.
                            </p>
                        </div>
                        <c:choose>
                            <c:when test="${currentUser.accountStatus.name() == 'VERIFIED'}">
                                <span class="cr-badge cr-badge-verified fs-6"><i class="bi bi-patch-check-fill"></i> Verified Student</span>
                            </c:when>
                            <c:when test="${currentUser.accountStatus.name() == 'PENDING_VERIFICATION'}">
                                <span class="cr-badge cr-badge-pending fs-6"><i class="bi bi-hourglass-split"></i> Pending Review</span>
                            </c:when>
                            <c:otherwise>
                                <span class="cr-badge cr-badge-error fs-6"><i class="bi bi-x-octagon-fill"></i> <c:out value="${currentUser.accountStatus.label}"/></span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <c:choose>
                        <c:when test="${currentUser.accountStatus.name() == 'VERIFIED'}">
                            <div class="alert cr-alert-success mb-4">
                                <strong>You are fully verified!</strong> You have full access to publish Sell, Rent, and Giveaway listings, submit purchase/rental requests, and message fellow students.
                            </div>
                            <div class="d-flex flex-wrap gap-2">
                                <a href="${pageContext.request.contextPath}/listings/create" class="btn btn-cr-primary">Create a Listing</a>
                                <a href="${pageContext.request.contextPath}/marketplace" class="btn btn-cr-outline">Browse Marketplace</a>
                            </div>
                        </c:when>
                        <c:when test="${currentUser.accountStatus.name() == 'PENDING_VERIFICATION'}">
                            <div class="alert cr-alert-warning mb-4">
                                <strong>Verification In Progress.</strong> Your Student ID card has been securely uploaded and queued for administrator review. While pending, you can browse the marketplace and update your profile, but publishing listings and submitting trade requests remain locked.
                            </div>
                            <c:if test="${not empty latestVerification}">
                                <div class="p-3 rounded mb-3" style="background: var(--cr-ivory); border: 1px solid var(--cr-border);">
                                    <div class="small"><strong>Submitted on:</strong> <fmt:formatDate value="${latestVerification.submittedAt}" pattern="dd MMM yyyy, hh:mm a"/></div>
                                    <div class="small"><strong>Document Type:</strong> <c:out value="${latestVerification.documentMimeType}"/></div>
                                    <div class="small text-muted mt-1"><i class="bi bi-shield-lock me-1"></i>Stored outside public web directories; visible only to authorized administrators.</div>
                                </div>
                            </c:if>
                        </c:when>
                        <c:when test="${currentUser.accountStatus.name() == 'REJECTED'}">
                            <div class="alert cr-alert-error mb-4">
                                <strong>Verification Rejected.</strong>
                                <c:if test="${not empty latestVerification and not empty latestVerification.reviewNotes}">
                                    <div class="mt-1">Reviewer note: <c:out value="${latestVerification.reviewNotes}"/></div>
                                </c:if>
                            </div>
                            <form method="post"
                                  action="${pageContext.request.contextPath}/verification/upload?_csrf=<c:out value='${csrfToken}'/>"
                                  enctype="multipart/form-data"
                                  class="needs-validation" novalidate data-guard-submit>
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <div class="mb-3">
                                    <label class="form-label" for="reuploadId">Upload a Clear Student ID Card (JPG, PNG, or PDF, max 6 MB)</label>
                                    <input id="reuploadId" name="studentIdCard" type="file" class="form-control" required
                                           accept=".jpg,.jpeg,.png,.pdf,image/jpeg,image/png,application/pdf">
                                </div>
                                <button type="submit" class="btn btn-cr-primary">Re-submit for Verification</button>
                            </form>
                        </c:when>
                    </c:choose>

                    <hr class="my-4">
                    <div class="row g-3 small text-muted">
                        <div class="col-md-6"><strong>College:</strong> <c:out value="${currentUser.collegeName}"/></div>
                        <div class="col-md-6"><strong>Roll Number:</strong> <c:out value="${currentUser.studentRollNumber}"/></div>
                        <div class="col-md-6"><strong>Department:</strong> <c:out value="${currentUser.department}"/></div>
                        <div class="col-md-6"><strong>Academic Year:</strong> <c:out value="${currentUser.academicYear}"/></div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

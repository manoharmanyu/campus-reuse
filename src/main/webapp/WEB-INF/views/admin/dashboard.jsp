<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-4">
    <div class="container">
        <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

        <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
            <div>
                <span class="cr-badge cr-badge-verified mb-1"><i class="bi bi-shield-lock-fill"></i> Role: ADMIN</span>
                <h1 class="h3 mb-0">Campus Reuse Administration</h1>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/admin/retention/purge" class="d-inline">
                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                <button type="submit" class="btn btn-cr-outline btn-sm">
                    <i class="bi bi-trash3 me-1"></i>Run ID Retention Purge Policy
                </button>
            </form>
        </div>

        <!-- Admin Navigation Tabs -->
        <ul class="nav nav-tabs mb-4 flex-nowrap overflow-auto">
            <li class="nav-item"><a class="nav-link ${activeTab == 'overview' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard?tab=overview">Overview</a></li>
            <li class="nav-item"><a class="nav-link ${activeTab == 'verifications' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard?tab=verifications">Student IDs (${pendingVerifications.size()})</a></li>
            <li class="nav-item"><a class="nav-link ${activeTab == 'users' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard?tab=users">Students</a></li>
            <li class="nav-item"><a class="nav-link ${activeTab == 'listings' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard?tab=listings">Listings</a></li>
            <li class="nav-item"><a class="nav-link ${activeTab == 'reports' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard?tab=reports">Reports (${metrics.openReports})</a></li>
            <li class="nav-item"><a class="nav-link ${activeTab == 'categories' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard?tab=categories">Categories</a></li>
            <li class="nav-item"><a class="nav-link ${activeTab == 'transactions' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard?tab=transactions">Transactions</a></li>
            <li class="nav-item"><a class="nav-link ${activeTab == 'privacy' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard?tab=privacy">Data Deletions (${deletionRequests.size()})</a></li>
            <li class="nav-item"><a class="nav-link ${activeTab == 'audit' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard?tab=audit">Audit Logs</a></li>
        </ul>

        <!-- TAB: OVERVIEW -->
        <c:if test="${activeTab == 'overview'}">
            <div class="row g-3 mb-4">
                <div class="col-6 col-md-3"><div class="cr-card p-3"><div class="cr-stat-num"><c:out value="${metrics.pendingVerifications}"/></div><div class="cr-stat-label">Pending ID Reviews</div></div></div>
                <div class="col-6 col-md-3"><div class="cr-card p-3"><div class="cr-stat-num"><c:out value="${metrics.verifiedStudents}"/> / <c:out value="${metrics.totalStudents}"/></div><div class="cr-stat-label">Verified Students</div></div></div>
                <div class="col-6 col-md-3"><div class="cr-card p-3"><div class="cr-stat-num"><c:out value="${metrics.availableListings}"/></div><div class="cr-stat-label">Available Listings</div></div></div>
                <div class="col-6 col-md-3"><div class="cr-card p-3"><div class="cr-stat-num"><c:out value="${metrics.openReports}"/></div><div class="cr-stat-label">Open Reports</div></div></div>
                <div class="col-6 col-md-3"><div class="cr-card p-3"><div class="cr-stat-num"><c:out value="${metrics.soldListings}"/></div><div class="cr-stat-label">Sold Items</div></div></div>
                <div class="col-6 col-md-3"><div class="cr-card p-3"><div class="cr-stat-num"><c:out value="${metrics.rentedListings}"/></div><div class="cr-stat-label">Active Rented Items</div></div></div>
                <div class="col-6 col-md-3"><div class="cr-card p-3"><div class="cr-stat-num"><c:out value="${metrics.givenAwayListings}"/></div><div class="cr-stat-label">Given Away Items</div></div></div>
                <div class="col-6 col-md-3"><div class="cr-card p-3"><div class="cr-stat-num"><c:out value="${metrics.completedTransactions}"/></div><div class="cr-stat-label">Completed Deals</div></div></div>
            </div>
        </c:if>

        <!-- TAB: PENDING STUDENT VERIFICATIONS -->
        <c:if test="${activeTab == 'verifications'}">
            <h2 class="h5 mb-3">Pending Student ID Verification Queue</h2>
            <c:choose>
                <c:when test="${not empty pendingVerifications}">
                    <div class="d-grid gap-3 mb-5">
                        <c:forEach var="v" items="${pendingVerifications}">
                            <div class="cr-card p-3 p-md-4">
                                <div class="row g-3 align-items-center">
                                    <div class="col-lg-6">
                                        <div class="fw-bold"><c:out value="${v.studentName}"/> <span class="text-muted fw-normal small">(#<c:out value="${v.studentRollNumber}"/>)</span></div>
                                        <div class="small text-muted"><c:out value="${v.studentCollegeEmail}"/></div>
                                        <div class="small"><c:out value="${v.studentCollegeName}"/> &bull; <c:out value="${v.studentDepartment}"/> (<c:out value="${v.studentCourseDegree}"/>, <c:out value="${v.studentAcademicYear}"/>)</div>
                                        <div class="small text-muted mt-1">Submitted: <fmt:formatDate value="${v.submittedAt}" pattern="dd MMM yyyy, hh:mm a"/></div>
                                    </div>
                                    <div class="col-lg-6">
                                        <div class="mb-2">
                                            <c:if test="${not empty v.documentFilename}">
                                                <button type="button" class="btn btn-cr-outline btn-sm"
                                                        data-bs-toggle="modal" data-bs-target="#studentIdPreviewModal"
                                                        data-doc-url="${pageContext.request.contextPath}/admin/verification-doc?id=${v.id}"
                                                        data-doc-mime="<c:out value='${v.documentMimeType}'/>"
                                                        data-student-name="<c:out value='${v.studentName}'/>">
                                                    <i class="bi bi-eye me-1"></i>Inspect Private Student ID
                                                </button>
                                            </c:if>
                                        </div>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/verifications/review" class="d-flex flex-wrap gap-2 align-items-center">
                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="verificationId" value="${v.id}">
                                            <input type="text" name="reviewNotes" class="form-control form-control-sm" placeholder="Optional note / rejection reason" style="max-width:260px;">
                                            <button type="submit" name="decision" value="approve" class="btn btn-cr-primary btn-sm">Approve</button>
                                            <button type="submit" name="decision" value="reject" class="btn btn-cr-danger btn-sm">Reject</button>
                                        </form>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="cr-card p-4 small text-muted mb-5">No pending student ID submissions right now.</div>
                </c:otherwise>
            </c:choose>

            <h2 class="h5 mb-3">Approved Verifications — Document Retention Control</h2>
            <div class="cr-card table-responsive">
                <table class="table cr-table mb-0">
                    <thead><tr><th>Student</th><th>Roll No.</th><th>Reviewed</th><th>ID File Status</th><th class="text-end">Retention Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="av" items="${approvedVerifications}">
                            <tr>
                                <td><c:out value="${av.studentName}"/><div class="small text-muted"><c:out value="${av.studentCollegeEmail}"/></div></td>
                                <td><c:out value="${av.studentRollNumber}"/></td>
                                <td><fmt:formatDate value="${av.reviewedAt}" pattern="dd MMM yyyy"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty av.documentFilename}"><span class="cr-badge cr-badge-pending">Stored Privately</span></c:when>
                                        <c:otherwise><span class="cr-badge cr-badge-verified">Purged</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end">
                                    <c:if test="${not empty av.documentFilename}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/verifications/purge-single" class="d-inline">
                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="verificationId" value="${av.id}">
                                            <button type="submit" class="btn btn-outline-danger btn-sm">Delete ID File</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty approvedVerifications}">
                            <tr><td colspan="5" class="text-center text-muted py-4">No approved student verifications yet.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </c:if>

        <!-- TAB: STUDENTS -->
        <c:if test="${activeTab == 'users'}">
            <div class="cr-card table-responsive">
                <table class="table cr-table mb-0">
                    <thead><tr><th>Student</th><th>College &amp; Dept</th><th>Roll No</th><th>Status</th><th class="text-end">Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="u" items="${students}">
                            <tr>
                                <td><strong><c:out value="${u.fullName}"/></strong><div class="small text-muted"><c:out value="${u.collegeEmail}"/></div></td>
                                <td class="small"><c:out value="${u.collegeName}"/><br><c:out value="${u.department}"/></td>
                                <td class="small"><c:out value="${u.studentRollNumber}"/></td>
                                <td><span class="cr-badge ${u.verified ? 'cr-badge-verified' : (u.accountStatus.name() == 'SUSPENDED' ? 'cr-badge-error' : 'cr-badge-pending')}"><c:out value="${u.accountStatus.label}"/></span></td>
                                <td class="text-end">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/users/suspend" class="d-inline">
                                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                        <input type="hidden" name="userId" value="${u.id}">
                                        <c:choose>
                                            <c:when test="${u.accountStatus.name() == 'SUSPENDED'}">
                                                <input type="hidden" name="action" value="reinstate">
                                                <button type="submit" class="btn btn-cr-primary btn-sm">Reinstate</button>
                                            </c:when>
                                            <c:otherwise>
                                                <input type="hidden" name="action" value="suspend">
                                                <input type="hidden" name="reason" value="Suspended by administrator review">
                                                <button type="submit" class="btn btn-outline-danger btn-sm">Suspend</button>
                                            </c:otherwise>
                                        </c:choose>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty students}">
                            <tr><td colspan="5" class="text-center text-muted py-4">No students have signed up yet.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </c:if>

        <!-- TAB: LISTINGS -->
        <c:if test="${activeTab == 'listings'}">
            <div class="cr-card table-responsive">
                <table class="table cr-table mb-0">
                    <thead><tr><th>Listing</th><th>Seller</th><th>Type &amp; Price</th><th>Status</th><th class="text-end">Moderation</th></tr></thead>
                    <tbody>
                        <c:forEach var="l" items="${allListings}">
                            <tr>
                                <td><a href="${pageContext.request.contextPath}/listing?id=${l.id}" class="fw-semibold"><c:out value="${l.title}"/></a><div class="small text-muted"><c:out value="${l.categoryName}"/></div></td>
                                <td class="small"><c:out value="${l.sellerName}"/></td>
                                <td class="small"><c:out value="${l.listingType.label}"/> &bull; <c:out value="${l.priceDisplay}"/></td>
                                <td><span class="cr-badge cr-badge-muted"><c:out value="${l.status.label}"/></span></td>
                                <td class="text-end">
                                    <c:if test="${l.status.name() != 'REMOVED'}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/listings/remove" class="d-inline">
                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="listingId" value="${l.id}">
                                            <input type="hidden" name="reason" value="Removed by campus moderator">
                                            <button type="submit" class="btn btn-outline-danger btn-sm">Remove Listing</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty allListings}">
                            <tr><td colspan="5" class="text-center text-muted py-4">No products have been uploaded yet.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </c:if>

        <!-- TAB: REPORTS -->
        <c:if test="${activeTab == 'reports'}">
            <div class="cr-card table-responsive">
                <table class="table cr-table mb-0">
                    <thead><tr><th>Reporter</th><th>Target</th><th>Reason &amp; Details</th><th>Status</th><th class="text-end">Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="rep" items="${reports}">
                            <tr>
                                <td class="small"><c:out value="${rep.reporterName}"/></td>
                                <td class="small">
                                    <c:if test="${not empty rep.reportedListingId}"><a href="${pageContext.request.contextPath}/listing?id=${rep.reportedListingId}"><c:out value="${rep.reportedListingTitle}"/></a><br></c:if>
                                    <c:if test="${not empty rep.reportedUserName}">User: <c:out value="${rep.reportedUserName}"/></c:if>
                                </td>
                                <td class="small"><strong><c:out value="${rep.reason}"/></strong><br><c:out value="${rep.details}"/></td>
                                <td><span class="cr-badge cr-badge-pending"><c:out value="${rep.status.label}"/></span></td>
                                <td class="text-end">
                                    <c:if test="${rep.status.name() == 'OPEN' or rep.status.name() == 'UNDER_REVIEW'}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/reports/resolve" class="d-inline-flex gap-1">
                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="reportId" value="${rep.id}">
                                            <input type="hidden" name="resolutionNotes" value="Reviewed by admin">
                                            <button type="submit" name="status" value="RESOLVED" class="btn btn-cr-primary btn-sm">Resolve</button>
                                            <button type="submit" name="status" value="DISMISSED" class="btn btn-outline-secondary btn-sm">Dismiss</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty reports}"><tr><td colspan="5" class="text-center text-muted py-4">No user reports found.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </c:if>

        <!-- TAB: CATEGORIES -->
        <c:if test="${activeTab == 'categories'}">
            <div class="row g-4">
                <div class="col-lg-4">
                    <div class="cr-card p-3">
                        <h2 class="h6 mb-3">Add Category</h2>
                        <form method="post" action="${pageContext.request.contextPath}/admin/categories/create" data-guard-submit>
                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                            <div class="mb-2"><label class="form-label small">Name *</label><input name="name" class="form-control form-control-sm" required></div>
                            <div class="mb-2"><label class="form-label small">Description</label><input name="description" class="form-control form-control-sm"></div>
                            <div class="mb-2"><label class="form-label small">Bootstrap Icon Class</label><input name="iconName" class="form-control form-control-sm" value="bi-box-seam"></div>
                            <div class="mb-3"><label class="form-label small">Display Order</label><input name="displayOrder" type="number" class="form-control form-control-sm" value="15"></div>
                            <button type="submit" class="btn btn-cr-primary btn-sm w-100">Create Category</button>
                        </form>
                    </div>
                </div>
                <div class="col-lg-8">
                    <div class="cr-card table-responsive">
                        <table class="table cr-table mb-0">
                            <thead><tr><th>Name</th><th>Active Listings</th><th>State</th><th class="text-end">Toggle</th></tr></thead>
                            <tbody>
                                <c:forEach var="cat" items="${categories}">
                                    <tr>
                                        <td><i class="bi ${cat.iconName} me-2"></i><strong><c:out value="${cat.name}"/></strong></td>
                                        <td><c:out value="${cat.activeListingCount}"/></td>
                                        <td><span class="cr-badge ${cat.active ? 'cr-badge-verified' : 'cr-badge-muted'}">${cat.active ? 'Active' : 'Hidden'}</span></td>
                                        <td class="text-end">
                                            <form method="post" action="${pageContext.request.contextPath}/admin/categories/toggle" class="d-inline">
                                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                                <input type="hidden" name="categoryId" value="${cat.id}">
                                                <input type="hidden" name="active" value="${not cat.active}">
                                                <button type="submit" class="btn btn-outline-secondary btn-sm">${cat.active ? 'Hide' : 'Enable'}</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </c:if>

        <!-- TAB: TRANSACTIONS -->
        <c:if test="${activeTab == 'transactions'}">
            <div class="cr-card table-responsive">
                <table class="table cr-table mb-0">
                    <thead><tr><th>ID</th><th>Listing</th><th>Type</th><th>Seller &rarr; Buyer</th><th>Amount</th><th>Status</th><th>Date</th></tr></thead>
                    <tbody>
                        <c:forEach var="t" items="${recentTransactions}">
                            <tr>
                                <td>#<c:out value="${t.id}"/></td>
                                <td><c:out value="${t.listingTitle}"/></td>
                                <td><c:out value="${t.transactionType.label}"/></td>
                                <td class="small"><c:out value="${t.sellerName}"/> &rarr; <c:out value="${t.buyerName}"/></td>
                                <td>${t.transactionType.name() == 'GIVEAWAY' ? 'FREE' : '₹'.concat(t.amount)}</td>
                                <td><span class="cr-badge cr-badge-muted"><c:out value="${t.status.label}"/></span></td>
                                <td class="small"><fmt:formatDate value="${t.createdAt}" pattern="dd MMM yyyy"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty recentTransactions}"><tr><td colspan="7" class="text-center text-muted py-4">No transactions recorded yet.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </c:if>

        <!-- TAB: DATA DELETION REQUESTS -->
        <c:if test="${activeTab == 'privacy'}">
            <h2 class="h5 mb-3">Student Data Deletion Requests (Right to Erasure)</h2>
            <div class="cr-card table-responsive">
                <table class="table cr-table mb-0">
                    <thead><tr><th>Student</th><th>Reason</th><th>Requested</th><th>Status</th><th class="text-end">Action</th></tr></thead>
                    <tbody>
                        <c:forEach var="dr" items="${deletionRequests}">
                            <tr>
                                <td class="small"><strong><c:out value="${dr.studentName}"/></strong><br><c:out value="${dr.studentEmail}"/></td>
                                <td class="small"><c:out value="${not empty dr.reason ? dr.reason : 'Not specified'}"/></td>
                                <td class="small"><fmt:formatDate value="${dr.requestedAt}" pattern="dd MMM yyyy, HH:mm"/></td>
                                <td><span class="cr-badge ${dr.status == 'COMPLETED' ? 'cr-badge-verified' : 'cr-badge-pending'}"><c:out value="${dr.status}"/></span></td>
                                <td class="text-end">
                                    <c:if test="${dr.status == 'PENDING'}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/deletion-requests/process" class="d-inline">
                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="deletionRequestId" value="${dr.id}">
                                            <button type="submit" class="btn btn-cr-danger btn-sm">Execute Erasure &amp; Purge ID</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty deletionRequests}"><tr><td colspan="5" class="text-center text-muted py-4">No student data deletion requests yet.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </c:if>

        <!-- TAB: SECURITY AUDIT LOGS -->
        <c:if test="${activeTab == 'audit'}">
            <div class="cr-card table-responsive">
                <table class="table cr-table mb-0">
                    <thead><tr><th>Timestamp</th><th>Admin</th><th>Action</th><th>Target</th><th>Details</th><th>IP</th></tr></thead>
                    <tbody>
                        <c:forEach var="log" items="${auditLogs}">
                            <tr>
                                <td class="small text-nowrap"><fmt:formatDate value="${log.createdAt}" pattern="dd MMM, HH:mm:ss"/></td>
                                <td class="small"><c:out value="${log.adminName}"/></td>
                                <td><span class="cr-badge cr-badge-muted"><c:out value="${log.action}"/></span></td>
                                <td class="small"><c:out value="${log.targetType}"/> #<c:out value="${log.targetId}"/></td>
                                <td class="small"><c:out value="${log.details}"/></td>
                                <td class="small text-muted"><c:out value="${log.ipAddress}"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty auditLogs}"><tr><td colspan="6" class="text-center text-muted py-4">No audit events yet.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </c:if>
    </div>
</main>

<!-- Secure Student ID Preview Modal -->
<div class="modal fade" id="studentIdPreviewModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-lg modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">Student ID Verification</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body text-center" id="idPreviewBody">
                Loading private verification document...
            </div>
            <div class="modal-footer justify-content-between">
                <span class="small text-muted"><i class="bi bi-shield-lock me-1"></i>Private document access is audit-logged.</span>
                <button type="button" class="btn btn-outline-secondary btn-sm" data-bs-dismiss="modal">Close</button>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

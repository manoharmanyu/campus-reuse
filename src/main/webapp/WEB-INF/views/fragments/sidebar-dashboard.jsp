<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="cr-card p-3 mb-3">
    <div class="fw-bold"><c:out value="${currentUser.fullName}"/></div>
    <div class="small text-muted mb-2"><c:out value="${currentUser.collegeName}"/></div>
    <c:choose>
        <c:when test="${currentUser.verified}">
            <span class="cr-badge cr-badge-verified"><i class="bi bi-patch-check-fill"></i> Verified Student</span>
        </c:when>
        <c:when test="${currentUser.accountStatus.name() == 'PENDING_VERIFICATION'}">
            <span class="cr-badge cr-badge-pending"><i class="bi bi-hourglass-split"></i> Verification Pending</span>
        </c:when>
        <c:otherwise>
            <span class="cr-badge cr-badge-error"><c:out value="${currentUser.accountStatus.label}"/></span>
        </c:otherwise>
    </c:choose>
</div>

<div class="list-group cr-side-nav mb-4">
    <a href="${pageContext.request.contextPath}/dashboard" class="list-group-item list-group-item-action ${param.active == 'dashboard' ? 'active' : ''}">
        <i class="bi bi-grid me-2"></i>Dashboard Overview
    </a>
    <a href="${pageContext.request.contextPath}/my-listings" class="list-group-item list-group-item-action ${param.active == 'listings' ? 'active' : ''}">
        <i class="bi bi-box-seam me-2"></i>My Listings
    </a>
    <a href="${pageContext.request.contextPath}/requests" class="list-group-item list-group-item-action ${param.active == 'requests' ? 'active' : ''}">
        <i class="bi bi-inboxes me-2"></i>Buy &amp; Giveaway Requests
    </a>
    <a href="${pageContext.request.contextPath}/rentals" class="list-group-item list-group-item-action ${param.active == 'rentals' ? 'active' : ''}">
        <i class="bi bi-calendar-range me-2"></i>Rental Management
    </a>
    <a href="${pageContext.request.contextPath}/messages" class="list-group-item list-group-item-action ${param.active == 'messages' ? 'active' : ''}">
        <i class="bi bi-chat-dots me-2"></i>Messages
        <c:if test="${unreadMsgCount > 0}"><span class="badge bg-warning text-dark float-end"><c:out value="${unreadMsgCount}"/></span></c:if>
    </a>
    <a href="${pageContext.request.contextPath}/transactions" class="list-group-item list-group-item-action ${param.active == 'transactions' ? 'active' : ''}">
        <i class="bi bi-receipt me-2"></i>Transaction History
    </a>
    <a href="${pageContext.request.contextPath}/saved" class="list-group-item list-group-item-action ${param.active == 'saved' ? 'active' : ''}">
        <i class="bi bi-bookmark me-2"></i>Saved Products
    </a>
    <a href="${pageContext.request.contextPath}/notifications" class="list-group-item list-group-item-action ${param.active == 'notifications' ? 'active' : ''}">
        <i class="bi bi-bell me-2"></i>Notifications
        <c:if test="${unreadNotifCount > 0}"><span class="badge bg-warning text-dark float-end"><c:out value="${unreadNotifCount}"/></span></c:if>
    </a>
    <a href="${pageContext.request.contextPath}/profile?id=${currentUser.id}" class="list-group-item list-group-item-action ${param.active == 'profile' ? 'active' : ''}">
        <i class="bi bi-person me-2"></i>Public Profile
    </a>
    <a href="${pageContext.request.contextPath}/profile/edit" class="list-group-item list-group-item-action ${param.active == 'settings' ? 'active' : ''}">
        <i class="bi bi-sliders me-2"></i>Account &amp; Privacy Settings
    </a>
    <a href="${pageContext.request.contextPath}/verification" class="list-group-item list-group-item-action ${param.active == 'verification' ? 'active' : ''}">
        <i class="bi bi-shield-check me-2"></i>Student Verification
    </a>
</div>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-expand-lg cr-navbar sticky-top" aria-label="Primary navigation">
    <div class="container">
        <a class="cr-brand" href="${pageContext.request.contextPath}/">
            <span class="cr-brand-mark">CR</span>
            <span>Campus Reuse</span>
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#crMainNav"
                aria-controls="crMainNav" aria-expanded="false" aria-label="Toggle navigation">
            <i class="bi bi-list fs-4"></i>
        </button>

        <div class="collapse navbar-collapse" id="crMainNav">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0 ms-lg-3 gap-lg-1">
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/">Home</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/marketplace">Browse Products</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/listings/create?type=SELL">Sell an Item</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/listings/create?type=RENT">Rent an Item</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/listings/create?type=GIVEAWAY">Give Away</a>
                </li>
            </ul>

            <div class="d-flex align-items-center gap-2 flex-wrap flex-lg-nowrap">
                <c:choose>
                    <c:when test="${not empty currentUser}">
                        <c:if test="${currentUser.admin}">
                            <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-cr-cta btn-sm">
                                <i class="bi bi-shield-lock me-1"></i>Admin Panel
                            </a>
                        </c:if>
                        <c:if test="${not currentUser.admin}">
                            <a href="${pageContext.request.contextPath}/messages" class="nav-link px-2" title="Messages" aria-label="Messages">
                                <i class="bi bi-chat-dots" aria-hidden="true"></i>
                                <c:if test="${unreadMsgCount > 0}">
                                    <span class="cr-nav-badge" aria-label="${unreadMsgCount} unread messages"><c:out value="${unreadMsgCount}"/></span>
                                </c:if>
                            </a>
                            <a href="${pageContext.request.contextPath}/notifications" class="nav-link px-2" title="Notifications" aria-label="Notifications">
                                <i class="bi bi-bell" aria-hidden="true"></i>
                                <c:if test="${unreadNotifCount > 0}">
                                    <span class="cr-nav-badge" aria-label="${unreadNotifCount} unread notifications"><c:out value="${unreadNotifCount}"/></span>
                                </c:if>
                            </a>
                            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-cr-outline-light btn-sm">
                                <i class="bi bi-grid me-1"></i>Dashboard
                            </a>
                            <a href="${pageContext.request.contextPath}/listings/create" class="btn btn-cr-cta btn-sm">
                                <i class="bi bi-plus-lg me-1"></i>List Item
                            </a>
                        </c:if>
                        <form method="post" action="${pageContext.request.contextPath}/logout" class="d-inline m-0">
                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                            <button type="submit" class="btn btn-cr-outline-light btn-sm">Sign Out</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-cr-outline-light btn-sm">Login</a>
                        <a href="${pageContext.request.contextPath}/register" class="btn btn-cr-cta btn-sm">Create Account</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</nav>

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
                    <jsp:param name="active" value="notifications"/>
                </jsp:include>
            </div>
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h1 class="h3 mb-0">Notifications</h1>
                    <c:if test="${not empty notifications}">
                        <button type="button" class="btn btn-cr-outline btn-sm js-mark-notif-read">Mark All Read</button>
                    </c:if>
                </div>

                <c:choose>
                    <c:when test="${not empty notifications}">
                        <div class="d-grid gap-2">
                            <c:forEach var="n" items="${notifications}">
                                <div class="cr-card p-3 d-flex justify-content-between align-items-start gap-3 ${not n.read ? 'border-success' : ''}">
                                    <div>
                                        <div class="d-flex align-items-center gap-2 mb-1">
                                            <c:if test="${not n.read}">
                                                <span class="badge bg-warning text-dark">New</span>
                                            </c:if>
                                            <strong class="small"><c:out value="${n.title}"/></strong>
                                        </div>
                                        <div class="small text-muted"><c:out value="${n.message}"/></div>
                                        <div class="text-muted mt-1" style="font-size:0.75rem;">
                                            <fmt:formatDate value="${n.createdAt}" pattern="dd MMM yyyy, hh:mm a"/>
                                        </div>
                                    </div>
                                    <div class="d-flex gap-2 flex-shrink-0">
                                        <c:if test="${not empty n.linkUrl}">
                                            <a href="${pageContext.request.contextPath}${n.linkUrl}" class="btn btn-cr-primary btn-sm">Open</a>
                                        </c:if>
                                        <c:if test="${not n.read}">
                                            <button type="button" class="btn btn-outline-secondary btn-sm js-mark-notif-read" data-notif-id="${n.id}">Read</button>
                                        </c:if>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="cr-card p-5 text-center text-muted">
                            <i class="bi bi-bell-slash fs-1 d-block mb-2"></i>
                            No notifications yet.
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

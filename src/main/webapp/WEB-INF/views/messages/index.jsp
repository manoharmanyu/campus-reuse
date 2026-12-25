<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-4">
    <div class="container">
        <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
        <h1 class="h3 mb-3">Student Messages</h1>

        <div class="row g-3">
            <!-- Left Conversations List -->
            <div class="col-md-4">
                <div class="cr-card overflow-hidden">
                    <div class="p-3 border-bottom fw-semibold small text-uppercase text-muted">Conversations</div>
                    <c:choose>
                        <c:when test="${not empty conversations}">
                            <div class="list-group list-group-flush">
                                <c:forEach var="conv" items="${conversations}">
                                    <a href="${pageContext.request.contextPath}/messages?peer=${conv.peerId}${not empty conv.listingId ? '&listing='.concat(conv.listingId) : ''}"
                                       class="list-group-item list-group-item-action ${not empty activePeer and activePeer.id == conv.peerId ? 'active' : ''}">
                                        <div class="d-flex justify-content-between align-items-center">
                                            <strong class="small"><c:out value="${conv.peerName}"/></strong>
                                            <c:if test="${conv.unreadCount > 0}">
                                                <span class="badge bg-warning text-dark"><c:out value="${conv.unreadCount}"/></span>
                                            </c:if>
                                        </div>
                                        <div class="small text-truncate opacity-75"><c:out value="${conv.lastMessage}"/></div>
                                    </a>
                                </c:forEach>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="p-4 small text-muted">No conversations yet. Message a verified student from any listing page.</div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <!-- Right Active Thread -->
            <div class="col-md-8">
                <div class="cr-card overflow-hidden">
                    <c:choose>
                        <c:when test="${not empty activePeer}">
                            <div class="p-3 d-flex justify-content-between align-items-center">
                                <div>
                                    <a href="${pageContext.request.contextPath}/profile?id=${activePeer.id}" class="fw-bold">
                                        <c:out value="${activePeer.fullName}"/>
                                    </a>
                                    <div class="small text-muted"><c:out value="${activePeer.collegeName}"/> &bull; <c:out value="${activePeer.department}"/></div>
                                </div>
                                <c:if test="${not empty contextListing}">
                                    <a href="${pageContext.request.contextPath}/listing?id=${contextListing.id}" class="cr-badge cr-badge-muted">
                                        Re: <c:out value="${contextListing.title}"/>
                                    </a>
                                </c:if>
                            </div>

                            <div id="messageThreadBox" class="cr-msg-thread">
                                <c:choose>
                                    <c:when test="${not empty activeMessages}">
                                        <c:forEach var="m" items="${activeMessages}">
                                            <div class="cr-msg-bubble ${m.senderId == currentUser.id ? 'cr-msg-mine' : 'cr-msg-theirs'}">
                                                <div><c:out value="${m.body}"/></div>
                                                <div class="small opacity-75 mt-1">
                                                    <fmt:formatDate value="${m.createdAt}" pattern="dd MMM, hh:mm a"/>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="text-center text-muted small py-5 js-empty-thread">Start the conversation below. Keep campus handovers safe and in public spots.</div>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="p-3">
                                <div id="msgErrorBox" class="alert cr-alert-error small py-2 d-none"></div>
                                <form id="ajaxMessageForm" method="post" action="${pageContext.request.contextPath}/messages/send">
                                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                    <input type="hidden" name="receiverId" value="${activePeer.id}">
                                    <c:if test="${not empty contextListing}">
                                        <input type="hidden" name="listingId" value="${contextListing.id}">
                                    </c:if>
                                    <div class="input-group">
                                        <textarea name="body" rows="2" class="form-control" maxlength="2000" required
                                                  placeholder="Write a message to ${activePeer.fullName}..."></textarea>
                                        <button type="submit" class="btn btn-cr-primary px-4">Send</button>
                                    </div>
                                </form>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="p-5 text-center text-muted">
                                <i class="bi bi-chat-square-text fs-1 d-block mb-2"></i>
                                Select a conversation or start one from any product listing.
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

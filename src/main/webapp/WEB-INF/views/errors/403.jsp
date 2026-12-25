<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-5">
    <div class="container text-center">
        <div class="cr-card p-5 mx-auto" style="max-width:560px;">
            <div class="display-4 fw-bold brand-font mb-2" style="color:var(--cr-error);">403</div>
            <h1 class="h4 mb-2"><c:out value="${not empty errorTitle ? errorTitle : 'Access Denied'}"/></h1>
            <p class="small text-muted mb-4">
                <c:out value="${not empty errorMessage ? errorMessage : 'You do not have permission to access this resource or perform this action.'}"/>
            </p>
            <div class="d-flex justify-content-center gap-2">
                <a href="${pageContext.request.contextPath}/" class="btn btn-cr-primary btn-sm">Back to Home</a>
                <a href="${pageContext.request.contextPath}/marketplace" class="btn btn-cr-outline btn-sm">Browse Marketplace</a>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

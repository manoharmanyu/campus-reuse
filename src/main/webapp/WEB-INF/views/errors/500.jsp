<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-5">
    <div class="container text-center">
        <div class="cr-card p-5 mx-auto" style="max-width:560px;">
            <div class="display-4 fw-bold brand-font mb-2" style="color:var(--cr-error);">500</div>
            <h1 class="h4 mb-2">Something Went Wrong</h1>
            <p class="small text-muted mb-4">An unexpected server error occurred while processing your request. Technical details have been logged privately for our engineering team.</p>
            <a href="${pageContext.request.contextPath}/" class="btn btn-cr-primary btn-sm">Return Home</a>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-5">
    <div class="container text-center">
        <div class="cr-card p-5 mx-auto" style="max-width:560px;">
            <div class="display-4 fw-bold brand-font mb-2">404</div>
            <h1 class="h4 mb-2">Page or Listing Not Found</h1>
            <p class="small text-muted mb-4">The campus listing or page you are looking for may have been removed or moved.</p>
            <div class="d-flex justify-content-center gap-2">
                <a href="${pageContext.request.contextPath}/marketplace" class="btn btn-cr-primary btn-sm">Explore Marketplace</a>
                <a href="${pageContext.request.contextPath}/" class="btn btn-cr-outline btn-sm">Return Home</a>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

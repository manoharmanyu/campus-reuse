<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content" class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-7 col-lg-6">
                <div class="cr-card p-4 p-md-5 text-center">
                    <c:choose>
                        <c:when test="${unsubscribed}">
                            <i class="bi bi-envelope-check fs-1 d-block mb-3" style="color: var(--cr-forest);" aria-hidden="true"></i>
                            <h1 class="h3 mb-2">You Have Been Unsubscribed</h1>
                            <p class="small text-muted mb-4">
                                You will no longer receive optional notification emails from Campus Reuse.
                                Essential security alerts (such as password resets you request) remain unaffected.
                                You can re-enable email alerts anytime from Account &amp; Privacy Settings.
                            </p>
                        </c:when>
                        <c:otherwise>
                            <i class="bi bi-envelope-slash fs-1 d-block mb-3 text-muted" aria-hidden="true"></i>
                            <h1 class="h3 mb-2">Unsubscribe Link Invalid or Expired</h1>
                            <p class="small text-muted mb-4">
                                You can manage your email preferences directly inside your Account &amp; Privacy Settings at any time.
                            </p>
                        </c:otherwise>
                    </c:choose>
                    <div class="d-flex justify-content-center gap-2">
                        <a href="${pageContext.request.contextPath}/profile/edit" class="btn btn-cr-primary btn-sm">Privacy Settings</a>
                        <a href="${pageContext.request.contextPath}/" class="btn btn-cr-outline btn-sm">Return Home</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

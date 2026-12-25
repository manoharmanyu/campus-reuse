<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-6 col-lg-5">
                <div class="cr-card p-4 p-md-5">
                    <h1 class="h3 mb-2">Reset Your Password</h1>
                    <p class="small text-muted mb-4">Enter your registered college email address. If an account exists, a time-limited, single-use reset link will be generated.</p>

                    <c:if test="${resetRequested}">
                        <div class="alert cr-alert-success">
                            <i class="bi bi-check-circle me-1"></i>
                            If your college email is registered, a single-use password reset link (valid for 30 minutes) has been issued.
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/forgot-password" class="needs-validation" novalidate data-guard-submit>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                        <div class="mb-3">
                            <label class="form-label" for="collegeEmail">College Email Address</label>
                            <input id="collegeEmail" name="collegeEmail" type="email" class="form-control" required placeholder="you@university.edu">
                        </div>
                        <div class="d-grid">
                            <button type="submit" class="btn btn-cr-primary">Send Reset Link</button>
                        </div>
                    </form>
                    <div class="mt-3 small text-center">
                        <a href="${pageContext.request.contextPath}/login">&larr; Back to Login</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

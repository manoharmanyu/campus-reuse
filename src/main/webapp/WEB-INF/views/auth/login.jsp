<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content" class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-7 col-lg-5">
                <div class="cr-card p-4 p-md-5">
                    <h1 class="h3 mb-1">Student Sign In</h1>
                    <p class="small text-muted mb-4">Sign in instantly with Google or your college email / username.</p>

                    <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

                    <!-- Direct-Press Google Login -->
                    <a href="${pageContext.request.contextPath}/auth/google" class="btn btn-outline-dark w-100 d-flex align-items-center justify-content-center gap-2 py-2 bg-white mb-3">
                        <svg width="18" height="18" viewBox="0 0 48 48" aria-hidden="true"><path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"/><path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"/><path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"/><path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"/></svg>
                        <span class="fw-semibold">Continue with Google</span>
                    </a>

                    <div class="d-flex align-items-center my-3">
                        <hr class="flex-grow-1"><span class="px-2 small text-muted">or sign in with password</span><hr class="flex-grow-1">
                    </div>

                    <form method="post" action="${pageContext.request.contextPath}/login" class="needs-validation" novalidate data-guard-submit>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="next" value="<c:out value='${next}'/>">

                        <div class="mb-3">
                            <label class="form-label" for="collegeEmail">College Email or Username</label>
                            <input id="collegeEmail" name="collegeEmail" type="text" class="form-control" required
                                   value="<c:out value='${collegeEmail}'/>" placeholder="you@university.edu or username" autocomplete="username">
                        </div>

                        <div class="mb-3">
                            <div class="d-flex justify-content-between align-items-center">
                                <label class="form-label" for="password">Password</label>
                                <a href="${pageContext.request.contextPath}/forgot-password" class="small text-decoration-underline">Forgot password?</a>
                            </div>
                            <input id="password" name="password" type="password" class="form-control" required autocomplete="current-password">
                        </div>

                        <div class="d-grid mt-4">
                            <button type="submit" class="btn btn-cr-primary btn-lg">Sign In</button>
                        </div>
                    </form>

                    <hr class="my-4">
                    <div class="text-center small">
                        New to Campus Reuse?
                        <a href="${pageContext.request.contextPath}/register" class="fw-semibold text-decoration-underline">Create a verified student account</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

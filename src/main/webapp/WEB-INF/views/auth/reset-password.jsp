<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-6 col-lg-5">
                <div class="cr-card p-4 p-md-5">
                    <h1 class="h3 mb-2">Choose a New Password</h1>
                    <p class="small text-muted mb-4">Your reset token is single-use and expires after 30 minutes.</p>
                    <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

                    <form method="post" action="${pageContext.request.contextPath}/reset-password" class="needs-validation" novalidate data-guard-submit>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="token" value="<c:out value='${token}'/>">
                        <div class="mb-3">
                            <label class="form-label" for="newPass">New Password</label>
                            <input id="newPass" name="password" type="password" class="form-control" required
                                   minlength="8" maxlength="72" pattern="^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,72}$">
                            <div class="form-text">Min 8 characters, uppercase, lowercase, and a number.</div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label" for="confirmNewPass">Confirm New Password</label>
                            <input id="confirmNewPass" name="confirmPassword" type="password" class="form-control" required
                                   data-match-target="#newPass">
                        </div>
                        <div class="d-grid">
                            <button type="submit" class="btn btn-cr-primary">Update Password</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

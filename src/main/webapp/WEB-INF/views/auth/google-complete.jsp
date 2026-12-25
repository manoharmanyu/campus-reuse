<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content" class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <div class="cr-card p-4 p-md-5">
                    <span class="cr-badge cr-badge-verified mb-2"><i class="bi bi-google" aria-hidden="true"></i> Google Account Verified</span>
                    <h1 class="h3 mb-1">Complete Your Student Verification</h1>
                    <p class="small text-muted mb-4">
                        Your Google account (<strong><c:out value="${googleEmail}"/></strong>) is authenticated.
                        Complete your campus details and upload your Student ID card to unlock Campus Reuse.
                    </p>

                    <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

                    <form method="post"
                          action="${pageContext.request.contextPath}/auth/google/complete?_csrf=<c:out value='${csrfToken}'/>"
                          enctype="multipart/form-data"
                          class="needs-validation" novalidate data-guard-submit>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">

                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <label class="form-label" for="gFullName">Full Name *</label>
                                <input id="gFullName" name="fullName" type="text" class="form-control" required value="<c:out value='${googleName}'/>">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label" for="gMobile">Mobile Number *</label>
                                <input id="gMobile" name="mobileNumber" type="tel" class="form-control" required placeholder="+91 98765 43210">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label" for="gCollege">College / University Name *</label>
                                <input id="gCollege" name="collegeName" type="text" class="form-control" required>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label" for="gRoll">Student ID / Roll Number *</label>
                                <input id="gRoll" name="studentRollNumber" type="text" class="form-control" required>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="gDept">Department *</label>
                                <input id="gDept" name="department" type="text" class="form-control" required>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="gCourse">Course / Degree *</label>
                                <input id="gCourse" name="courseDegree" type="text" class="form-control" required>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="gYear">Academic Year *</label>
                                <select id="gYear" name="academicYear" class="form-select" required>
                                    <option value="">Select Year</option>
                                    <option value="1st Year">1st Year</option>
                                    <option value="2nd Year">2nd Year</option>
                                    <option value="3rd Year">3rd Year</option>
                                    <option value="4th Year">4th Year</option>
                                    <option value="Postgraduate">Postgraduate</option>
                                </select>
                            </div>
                        </div>

                        <div class="p-3 rounded mb-3" style="background: var(--cr-ivory); border: 1px solid var(--cr-border);">
                            <label class="form-label" for="gIdCard">Upload Official College Student ID Card (JPG, PNG, or PDF, max 6 MB) *</label>
                            <input id="gIdCard" name="studentIdCard" type="file" class="form-control" required accept=".jpg,.jpeg,.png,.pdf,image/jpeg,image/png,application/pdf">
                        </div>

                        <div class="form-check mb-4">
                            <input id="gAgeConsent" name="ageConsent" type="checkbox" class="form-check-input" required>
                            <label class="form-check-label small" for="gAgeConsent">
                                I confirm that I am an enrolled college student aged 18+ (or 16–17 with guardian consent) and agree to the Terms &amp; Privacy Policy. *
                            </label>
                        </div>

                        <button type="submit" class="btn btn-cr-primary btn-lg">Finish Google Sign-In &amp; Submit ID</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

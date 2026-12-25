<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content" class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-lg-9 col-xl-8">
                <div class="cr-card p-4 p-md-5">
                    <div class="mb-4">
                        <span class="cr-badge cr-badge-verified mb-2"><i class="bi bi-shield-check"></i> Student-Only Marketplace</span>
                        <h1 class="h2 mb-1">Create Your Student Account</h1>
                        <p class="text-muted small mb-0">
                            A valid college Student ID card is compulsory. After submission, an administrator will review your ID
                            before you can publish listings or initiate campus trades.
                        </p>
                    </div>

                    <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

                    <!-- Direct-Press Google Registration -->
                    <a href="${pageContext.request.contextPath}/auth/google" class="btn btn-outline-dark w-100 d-flex align-items-center justify-content-center gap-2 py-2 bg-white mb-3">
                        <svg width="18" height="18" viewBox="0 0 48 48" aria-hidden="true"><path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"/><path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"/><path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"/><path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"/></svg>
                        <span class="fw-semibold">Continue with Google</span>
                    </a>
                    <div class="d-flex align-items-center my-3">
                        <hr class="flex-grow-1"><span class="px-2 small text-muted">or register with college email</span><hr class="flex-grow-1">
                    </div>

                    <form method="post"
                          action="${pageContext.request.contextPath}/register?_csrf=<c:out value='${csrfToken}'/>"
                          enctype="multipart/form-data"
                          class="needs-validation" novalidate data-guard-submit>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">

                        <h2 class="h6 text-uppercase text-muted border-bottom pb-2 mb-3">Personal &amp; Contact Information</h2>
                        <div class="row g-3 mb-4">
                            <div class="col-md-6">
                                <label class="form-label" for="fullName">Full Name *</label>
                                <input id="fullName" name="fullName" type="text" class="form-control" required minlength="2" maxlength="120"
                                       value="<c:out value='${form_fullName}'/>" placeholder="e.g. Ananya Sharma">
                                <div class="invalid-feedback">Please enter your full name as printed on your Student ID.</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label" for="mobileNumber">Mobile Number *</label>
                                <input id="mobileNumber" name="mobileNumber" type="tel" class="form-control" required
                                       pattern="^[+]?[0-9\s\-()]{8,20}$"
                                       value="<c:out value='${form_mobileNumber}'/>" placeholder="+91 98765 43210">
                                <div class="invalid-feedback">Enter a valid 8-20 digit phone number.</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label" for="collegeEmail">College Email Address *</label>
                                <input id="collegeEmail" name="collegeEmail" type="email" class="form-control" required maxlength="160"
                                       value="<c:out value='${form_collegeEmail}'/>" placeholder="you@university.edu">
                                <div class="form-text">Used for login and campus verification.</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label" for="personalEmail">Personal Email Address <span class="text-muted fw-normal">(Optional)</span></label>
                                <input id="personalEmail" name="personalEmail" type="email" class="form-control" maxlength="160"
                                       value="<c:out value='${form_personalEmail}'/>" placeholder="you@gmail.com">
                                <div class="form-text">Optional — provide only if you want an alternate recovery email after graduation.</div>
                            </div>
                        </div>

                        <h2 class="h6 text-uppercase text-muted border-bottom pb-2 mb-3">Academic Details</h2>
                        <div class="row g-3 mb-4">
                            <div class="col-md-6">
                                <label class="form-label" for="collegeName">College / University Name *</label>
                                <input id="collegeName" name="collegeName" type="text" class="form-control" required maxlength="160"
                                       value="<c:out value='${form_collegeName}'/>" placeholder="e.g. National Institute of Technology">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label" for="studentRollNumber">Student ID / Roll Number *</label>
                                <input id="studentRollNumber" name="studentRollNumber" type="text" class="form-control" required maxlength="60"
                                       value="<c:out value='${form_studentRollNumber}'/>" placeholder="e.g. 22CS1048">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="department">Department *</label>
                                <input id="department" name="department" type="text" class="form-control" required maxlength="120"
                                       value="<c:out value='${form_department}'/>" placeholder="Computer Science">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="courseDegree">Course / Degree *</label>
                                <input id="courseDegree" name="courseDegree" type="text" class="form-control" required maxlength="120"
                                       value="<c:out value='${form_courseDegree}'/>" placeholder="B.Tech / B.Sc / MBA">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="academicYear">Academic Year *</label>
                                <select id="academicYear" name="academicYear" class="form-select" required>
                                    <option value="">Select Year</option>
                                    <option value="1st Year" ${form_academicYear == '1st Year' ? 'selected' : ''}>1st Year</option>
                                    <option value="2nd Year" ${form_academicYear == '2nd Year' ? 'selected' : ''}>2nd Year</option>
                                    <option value="3rd Year" ${form_academicYear == '3rd Year' ? 'selected' : ''}>3rd Year</option>
                                    <option value="4th Year" ${form_academicYear == '4th Year' ? 'selected' : ''}>4th Year</option>
                                    <option value="5th Year / Dual" ${form_academicYear == '5th Year / Dual' ? 'selected' : ''}>5th Year / Dual</option>
                                    <option value="Postgraduate" ${form_academicYear == 'Postgraduate' ? 'selected' : ''}>Postgraduate</option>
                                    <option value="PhD / Research" ${form_academicYear == 'PhD / Research' ? 'selected' : ''}>PhD / Research</option>
                                </select>
                            </div>
                        </div>

                        <h2 class="h6 text-uppercase text-muted border-bottom pb-2 mb-3">Mandatory Student ID Verification</h2>
                        <div class="p-3 rounded mb-4" style="background: var(--cr-ivory); border: 1px solid var(--cr-border);">
                            <label class="form-label" for="studentIdCard">Upload Official College Student ID Card (JPG, PNG, or PDF, max 6 MB) *</label>
                            <input id="studentIdCard" name="studentIdCard" type="file" class="form-control" required
                                   accept=".jpg,.jpeg,.png,.pdf,image/jpeg,image/png,application/pdf">
                            <div class="small text-muted mt-2">
                                <i class="bi bi-lock-fill me-1"></i>
                                Stored privately outside public web directories. Accessible only to authorized verification administrators and purged automatically under our <a href="${pageContext.request.contextPath}/privacy" class="text-decoration-underline">retention policy</a>.
                            </div>
                        </div>

                        <h2 class="h6 text-uppercase text-muted border-bottom pb-2 mb-3">Account Password</h2>
                        <div class="row g-3 mb-4">
                            <div class="col-md-6">
                                <label class="form-label" for="regPassword">Password *</label>
                                <input id="regPassword" name="password" type="password" class="form-control" required
                                       minlength="8" maxlength="72"
                                       pattern="^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,72}$">
                                <div class="form-text">Min 8 characters with uppercase, lowercase, and a digit.</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label" for="confirmPassword">Confirm Password *</label>
                                <input id="confirmPassword" name="confirmPassword" type="password" class="form-control" required
                                       data-match-target="#regPassword">
                                <div class="invalid-feedback">Passwords must match.</div>
                            </div>
                        </div>

                        <div class="form-check mb-4">
                            <input id="ageConsent" name="ageConsent" type="checkbox" class="form-check-input" required>
                            <label class="form-check-label small" for="ageConsent">
                                I confirm that I am an enrolled college student aged <strong>18 or older</strong> (or 16–17 with parent/guardian consent for university enrollment), and I agree to the
                                <a href="${pageContext.request.contextPath}/terms" class="text-decoration-underline">Terms &amp; Conditions</a>,
                                <a href="${pageContext.request.contextPath}/privacy" class="text-decoration-underline">Privacy Policy</a>, and
                                <a href="${pageContext.request.contextPath}/refund-policy" class="text-decoration-underline">Refund Policy</a>. *
                            </label>
                            <div class="invalid-feedback">Please confirm age eligibility and policy agreement to register.</div>
                        </div>

                        <div class="d-grid d-md-flex justify-content-md-between align-items-center gap-3 pt-2">
                            <span class="small text-muted">
                                Already registered? <a href="${pageContext.request.contextPath}/login" class="fw-semibold text-decoration-underline">Sign in here</a>
                            </span>
                            <button type="submit" class="btn btn-cr-primary btn-lg px-4">
                                <i class="bi bi-person-check me-2"></i>Submit Registration &amp; ID
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

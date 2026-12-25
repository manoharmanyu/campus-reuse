<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content" class="py-4">
    <div class="container">
        <div class="row g-4">
            <div class="col-lg-3">
                <jsp:include page="/WEB-INF/views/fragments/sidebar-dashboard.jsp">
                    <jsp:param name="active" value="settings"/>
                </jsp:include>
            </div>
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <div class="cr-card p-4">
                    <h1 class="h3 mb-1">Profile &amp; Contact Privacy Settings</h1>
                    <p class="small text-muted mb-4">Update your permitted profile fields and control whether verified students can see your contact details. Verification status and student roll number are locked and admin-controlled.</p>

                    <form method="post"
                          action="${pageContext.request.contextPath}/profile/edit?_csrf=<c:out value='${csrfToken}'/>"
                          enctype="multipart/form-data"
                          class="needs-validation" novalidate data-guard-submit>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">

                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <label class="form-label">Full Name *</label>
                                <input name="fullName" type="text" class="form-control" required value="<c:out value='${currentUser.fullName}'/>">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">Verification Status (Read-Only)</label>
                                <input type="text" class="form-control bg-light" value="<c:out value='${currentUser.accountStatus.label}'/>" readonly disabled>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">College Email (Locked)</label>
                                <input type="email" class="form-control bg-light" value="<c:out value='${currentUser.collegeEmail}'/>" readonly disabled>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">Personal Email <span class="text-muted fw-normal">(Optional)</span></label>
                                <input name="personalEmail" type="email" class="form-control" value="<c:out value='${currentUser.personalEmail}'/>">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label">Mobile Number *</label>
                                <input name="mobileNumber" type="tel" class="form-control" required value="<c:out value='${currentUser.mobileNumber}'/>">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label">Department *</label>
                                <input name="department" type="text" class="form-control" required value="<c:out value='${currentUser.department}'/>">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label">Course / Degree *</label>
                                <input name="courseDegree" type="text" class="form-control" required value="<c:out value='${currentUser.courseDegree}'/>">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label">Academic Year *</label>
                                <input name="academicYear" type="text" class="form-control" required value="<c:out value='${currentUser.academicYear}'/>">
                            </div>
                            <div class="col-md-8">
                                <label class="form-label">Campus / Hostel Location</label>
                                <input name="campusLocation" type="text" class="form-control" value="<c:out value='${profile.campusLocation}'/>" placeholder="e.g. Hostel 4, North Campus">
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Short Bio</label>
                            <textarea name="bio" rows="3" maxlength="500" class="form-control" placeholder="Tell campus peers a little about yourself..."><c:out value="${profile.bio}"/></textarea>
                        </div>

                        <div class="mb-4">
                            <label class="form-label">Profile Picture (JPG or PNG, max 5 MB)</label>
                            <input name="profilePicture" type="file" class="form-control" accept=".jpg,.jpeg,.png,image/jpeg,image/png">
                        </div>

                        <h2 class="h6 text-uppercase text-muted border-bottom pb-2 mb-3">Contact Preferences &amp; Privacy</h2>
                        <div class="mb-3">
                            <label class="form-label">Preferred Contact Method</label>
                            <select name="preferredContactMethod" class="form-select">
                                <c:forEach var="cm" items="${contactMethods}">
                                    <option value="${cm.name()}" ${profile.preferredContactMethod == cm ? 'selected' : ''}><c:out value="${cm.label}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-check mb-2">
                            <input id="showEmail" class="form-check-input" type="checkbox" name="showEmailToVerified" ${profile.showEmailToVerified ? 'checked' : ''}>
                            <label class="form-check-label small" for="showEmail">Allow verified students to view my college email on my listings &amp; profile</label>
                        </div>
                        <div class="form-check mb-2">
                            <input id="showPhone" class="form-check-input" type="checkbox" name="showPhoneToVerified" ${profile.showPhoneToVerified ? 'checked' : ''}>
                            <label class="form-check-label small" for="showPhone">Allow verified students to view my mobile number (unchecked keeps it completely private)</label>
                        </div>
                        <div class="form-check mb-4">
                            <input id="emailOptIn" class="form-check-input" type="checkbox" name="emailNotificationsOptIn" ${profile.emailNotificationsOptIn ? 'checked' : ''}>
                            <label class="form-check-label small" for="emailOptIn">
                                Receive optional email digests for new messages &amp; requests (unchecked by default; every email includes a one-click unsubscribe link)
                            </label>
                            <c:if test="${not empty profile.emailUnsubscribeToken and profile.emailNotificationsOptIn}">
                                <div class="small mt-1">
                                    <a href="${pageContext.request.contextPath}/email/unsubscribe?token=${profile.emailUnsubscribeToken}" class="text-decoration-underline">One-click unsubscribe from all optional emails</a>
                                </div>
                            </c:if>
                        </div>

                        <button type="submit" class="btn btn-cr-primary">Save Profile Settings</button>
                    </form>
                </div>

                <!-- Right to Erasure / Account & Data Deletion Request -->
                <div class="cr-card p-4 mt-4 border-danger">
                    <h2 class="h5 mb-1" style="color: var(--cr-error);">Request Account &amp; Personal Data Deletion</h2>
                    <p class="small text-muted mb-3">
                        Under our Privacy Policy, you may request permanent deletion of your personal data and immediate erasure of any stored Student ID verification file at any time, with no hoops or waiting tricks.
                    </p>
                    <c:choose>
                        <c:when test="${hasPendingDeletion}">
                            <div class="alert cr-alert-warning small mb-0">
                                <i class="bi bi-hourglass-split me-1" aria-hidden="true"></i>
                                <strong>Deletion Request Pending:</strong> Our privacy team has received your deletion request and will complete anonymization and ID file erasure promptly.
                            </div>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${pageContext.request.contextPath}/privacy/delete-request" data-guard-submit>
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <div class="mb-3">
                                    <label class="form-label small" for="delReason">Reason (Optional)</label>
                                    <input id="delReason" name="reason" type="text" maxlength="500" class="form-control form-control-sm"
                                           placeholder="e.g. Graduated from university / no longer need account">
                                </div>
                                <button type="submit" class="btn btn-cr-danger btn-sm">Submit Permanent Data Deletion Request</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

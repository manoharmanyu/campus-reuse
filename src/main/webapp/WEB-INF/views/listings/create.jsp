<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-4">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <div class="cr-card p-4 p-md-5">
                    <h1 class="h3 mb-1">List an Item on Campus Reuse</h1>
                    <p class="small text-muted mb-4">Choose whether you want to sell, rent, or give away your item to fellow verified students.</p>

                    <form method="post"
                          action="${pageContext.request.contextPath}/listings/create?_csrf=<c:out value='${csrfToken}'/>"
                          enctype="multipart/form-data"
                          class="needs-validation" novalidate data-guard-submit>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">

                        <div class="mb-4">
                            <label class="form-label d-block">Listing Type *</label>
                            <div class="btn-group w-100" role="group" aria-label="Listing type">
                                <input type="radio" class="btn-check" name="listingType" id="typeSell" value="SELL"
                                       ${empty defaultType or defaultType == 'SELL' ? 'checked' : ''}>
                                <label class="btn btn-outline-success" for="typeSell"><i class="bi bi-tag me-1"></i>Sell Item</label>

                                <input type="radio" class="btn-check" name="listingType" id="typeRent" value="RENT"
                                       ${defaultType == 'RENT' ? 'checked' : ''}>
                                <label class="btn btn-outline-success" for="typeRent"><i class="bi bi-calendar-week me-1"></i>Rent Item</label>

                                <input type="radio" class="btn-check" name="listingType" id="typeGiveaway" value="GIVEAWAY"
                                       ${defaultType == 'GIVEAWAY' ? 'checked' : ''}>
                                <label class="btn btn-outline-success" for="typeGiveaway"><i class="bi bi-gift me-1"></i>Free Giveaway</label>
                            </div>
                        </div>

                        <div id="giveawayNotice" class="alert cr-alert-success small d-none mb-3">
                            <i class="bi bi-gift-fill me-1"></i>
                            <strong>FREE / GIVEAWAY Mode:</strong> This listing will be clearly labeled as FREE for campus students to request and pick up.
                        </div>

                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <label class="form-label" for="title">Product Title *</label>
                                <input id="title" name="title" type="text" class="form-control" required minlength="4" maxlength="180"
                                       placeholder="e.g. Casio fx-991EX Scientific Calculator">
                            </div>
                            <div class="col-md-3">
                                <label class="form-label" for="brandModel">Brand / Model</label>
                                <input id="brandModel" name="brandModel" type="text" class="form-control" maxlength="120"
                                       placeholder="e.g. Casio / Dell XPS 13">
                            </div>
                            <div class="col-md-3">
                                <label class="form-label" for="categoryId">Category *</label>
                                <select id="categoryId" name="categoryId" class="form-select" required>
                                    <option value="">Select Category</option>
                                    <c:forEach var="cat" items="${categories}">
                                        <option value="${cat.id}"><c:out value="${cat.name}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                        </div>

                        <div class="row g-3 mb-3">
                            <div class="col-md-3">
                                <label class="form-label" for="productCondition">Product Condition *</label>
                                <select id="productCondition" name="productCondition" class="form-select" required>
                                    <option value="">Select Condition</option>
                                    <c:forEach var="cond" items="${conditions}">
                                        <option value="${cond.name()}"><c:out value="${cond.label}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-3">
                                <label class="form-label" for="itemAgeUsage">Age / Usage Duration</label>
                                <input id="itemAgeUsage" name="itemAgeUsage" type="text" class="form-control" maxlength="120"
                                       placeholder="e.g. Used 1 semester">
                            </div>
                            <div id="priceFieldGroup" class="col-md-3">
                                <label id="priceFieldLabel" class="form-label" for="priceInput">Selling Price (₹) *</label>
                                <input id="priceInput" name="price" type="number" min="1" step="1" class="form-control" required placeholder="e.g. 650">
                            </div>
                            <div class="col-md-3">
                                <label class="form-label" for="locationCampus">Pickup Location / Campus *</label>
                                <input id="locationCampus" name="locationCampus" type="text" class="form-control" required maxlength="150"
                                       placeholder="e.g. Hostel Block C">
                            </div>
                        </div>

                        <!-- Rent-Specific Fields -->
                        <div id="rentFieldsGroup" class="p-3 rounded mb-3 d-none" style="background: var(--cr-ivory); border: 1px solid var(--cr-border);">
                            <h2 class="h6 mb-3">Rental Details</h2>
                            <div class="row g-3 mb-3">
                                <div class="col-md-4">
                                    <label class="form-label" for="rentalDurationType">Rental Billing Period *</label>
                                    <select id="rentalDurationType" name="rentalDurationType" class="form-select">
                                        <c:forEach var="d" items="${rentalDurations}">
                                            <option value="${d.name()}"><c:out value="${d.label}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div id="customDurationWrap" class="col-md-4 d-none">
                                    <label class="form-label" for="customDurationLabel">Custom Period Label *</label>
                                    <input id="customDurationLabel" name="customDurationLabel" type="text" class="form-control"
                                           maxlength="80" placeholder="e.g. Per Semester / Exam Week">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label" for="securityDeposit">Security Deposit (₹, optional)</label>
                                    <input id="securityDeposit" name="securityDeposit" type="number" min="0" step="1" class="form-control" placeholder="0">
                                </div>
                            </div>
                            <div>
                                <label class="form-label" for="rentalTerms">Rental Terms &amp; Care Instructions</label>
                                <textarea id="rentalTerms" name="rentalTerms" rows="2" class="form-control"
                                          placeholder="e.g. Return with charger and case intact. Show student ID at pickup."></textarea>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label class="form-label" for="description">Description *</label>
                            <textarea id="description" name="description" rows="4" class="form-control" required minlength="10" maxlength="4000"
                                      placeholder="Include brand, model, age, any wear-and-tear, and accessories included..."></textarea>
                        </div>

                        <div class="mb-4">
                            <label class="form-label" for="productImages">Product Photos (Compulsory — 1 to 4 JPG or PNG photos, max 5 MB each) *</label>
                            <input id="productImages" name="productImages" type="file" class="form-control" required multiple
                                   accept=".jpg,.jpeg,.png,image/jpeg,image/png">
                            <div class="form-text">Products require at least one real uploaded photo before the Buy / Rent / Claim provision is activated. All photos are server-validated and re-encoded.</div>
                            <div id="productImagePreview" class="d-flex flex-wrap gap-2 mt-2"></div>
                        </div>

                        <div class="d-flex justify-content-end gap-2">
                            <a href="${pageContext.request.contextPath}/my-listings" class="btn btn-outline-secondary">Cancel</a>
                            <button type="submit" class="btn btn-cr-primary px-4">Publish Listing</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

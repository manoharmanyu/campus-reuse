<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-4">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-lg-9">
                <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
                <div class="cr-card p-4 p-md-5">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h1 class="h3 mb-0">Edit Listing</h1>
                        <span class="cr-badge cr-badge-muted"><c:out value="${listing.listingType.label}"/> &bull; <c:out value="${listing.status.label}"/></span>
                    </div>

                    <form method="post"
                          action="${pageContext.request.contextPath}/listings/edit?_csrf=<c:out value='${csrfToken}'/>"
                          enctype="multipart/form-data"
                          class="needs-validation" novalidate data-guard-submit>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="listingId" value="${listing.id}">

                        <div class="row g-3 mb-3">
                            <div class="col-md-5">
                                <label class="form-label" for="editTitle">Product Title *</label>
                                <input id="editTitle" name="title" type="text" class="form-control" required minlength="4" maxlength="180"
                                       value="<c:out value='${listing.title}'/>">
                            </div>
                            <div class="col-md-3">
                                <label class="form-label" for="editBrand">Brand / Model</label>
                                <input id="editBrand" name="brandModel" type="text" class="form-control" maxlength="120"
                                       value="<c:out value='${listing.brandModel}'/>">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label" for="editCategory">Category *</label>
                                <select id="editCategory" name="categoryId" class="form-select" required>
                                    <c:forEach var="cat" items="${categories}">
                                        <option value="${cat.id}" ${listing.categoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                        </div>

                        <div class="row g-3 mb-3">
                            <div class="col-md-3">
                                <label class="form-label" for="editCond">Condition *</label>
                                <select id="editCond" name="productCondition" class="form-select" required>
                                    <c:forEach var="cond" items="${conditions}">
                                        <option value="${cond.name()}" ${listing.productCondition == cond ? 'selected' : ''}><c:out value="${cond.label}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-3">
                                <label class="form-label" for="editAge">Age / Usage</label>
                                <input id="editAge" name="itemAgeUsage" type="text" class="form-control" maxlength="120"
                                       value="<c:out value='${listing.itemAgeUsage}'/>">
                            </div>
                            <c:if test="${listing.listingType.name() != 'GIVEAWAY'}">
                                <div class="col-md-3">
                                    <label class="form-label" for="editPrice">Price (₹) *</label>
                                    <input id="editPrice" name="price" type="number" min="1" step="1" class="form-control" required
                                           value="<fmt:formatNumber value='${listing.price}' groupingUsed='false' maxFractionDigits='0'/>">
                                </div>
                            </c:if>
                            <div class="col-md-3">
                                <label class="form-label" for="editCampus">Pickup Location *</label>
                                <input id="editCampus" name="locationCampus" type="text" class="form-control" required
                                       value="<c:out value='${listing.locationCampus}'/>">
                            </div>
                        </div>

                        <c:if test="${listing.listingType.name() == 'RENT'}">
                            <div class="p-3 rounded mb-3" style="background: var(--cr-ivory); border: 1px solid var(--cr-border);">
                                <div class="row g-3 mb-2">
                                    <div class="col-md-4">
                                        <label class="form-label" for="rentalDurationType">Billing Period</label>
                                        <select id="rentalDurationType" name="rentalDurationType" class="form-select">
                                            <c:forEach var="d" items="${rentalDurations}">
                                                <option value="${d.name()}" ${listing.rentalDurationType == d ? 'selected' : ''}><c:out value="${d.label}"/></option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div id="customDurationWrap" class="col-md-4">
                                        <label class="form-label">Custom Period Label</label>
                                        <input name="customDurationLabel" type="text" class="form-control" value="<c:out value='${listing.customDurationLabel}'/>">
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label">Security Deposit (₹)</label>
                                        <input name="securityDeposit" type="number" min="0" step="1" class="form-control"
                                               value="<fmt:formatNumber value='${listing.securityDeposit}' groupingUsed='false' maxFractionDigits='0'/>">
                                    </div>
                                </div>
                                <label class="form-label">Rental Terms</label>
                                <textarea name="rentalTerms" rows="2" class="form-control"><c:out value="${listing.rentalTerms}"/></textarea>
                            </div>
                        </c:if>

                        <div class="mb-3">
                            <label class="form-label" for="editDesc">Description *</label>
                            <textarea id="editDesc" name="description" rows="4" class="form-control" required minlength="10"><c:out value="${listing.description}"/></textarea>
                        </div>

                        <div class="mb-4">
                            <label class="form-label">Add More Photos (optional, JPG/PNG)</label>
                            <input name="productImages" type="file" class="form-control" multiple accept=".jpg,.jpeg,.png,image/jpeg,image/png">
                        </div>

                        <div class="d-flex justify-content-end gap-2">
                            <a href="${pageContext.request.contextPath}/my-listings" class="btn btn-outline-secondary">Cancel</a>
                            <button type="submit" class="btn btn-cr-primary">Save Changes</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-4">
    <div class="container">
        <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

        <div class="row g-4">
            <!-- Left Filter Sidebar -->
            <div class="col-lg-3">
                <form method="get" action="${pageContext.request.contextPath}/search" class="cr-card p-3 p-md-4">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h2 class="h6 mb-0 text-uppercase">Filter Products</h2>
                        <a href="${pageContext.request.contextPath}/search" class="small text-decoration-underline">Reset</a>
                    </div>

                    <div class="mb-3">
                        <label class="form-label small" for="fQuery">Keyword / Product Name</label>
                        <input id="fQuery" type="text" name="q" class="form-control form-control-sm"
                               value="<c:out value='${filter.query}'/>" placeholder="e.g. Dell, Algorithms, Cycle">
                    </div>

                    <div class="mb-3">
                        <label class="form-label small" for="fType">Transaction Type</label>
                        <select id="fType" name="type" class="form-select form-select-sm">
                            <option value="">All Types (Sell / Rent / Giveaway)</option>
                            <c:forEach var="t" items="${listingTypes}">
                                <option value="${t.name()}" ${filter.listingType == t ? 'selected' : ''}><c:out value="${t.label}"/></option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label class="form-label small" for="fCat">Category</label>
                        <select id="fCat" name="category" class="form-select form-select-sm">
                            <option value="">All Categories</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.id}" ${filter.categoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label class="form-label small">Price Range (₹)</label>
                        <div class="row g-2">
                            <div class="col-6">
                                <input type="number" name="minPrice" min="0" step="1" class="form-control form-control-sm"
                                       value="<c:out value='${filter.minPrice}'/>" placeholder="Min">
                            </div>
                            <div class="col-6">
                                <input type="number" name="maxPrice" min="0" step="1" class="form-control form-control-sm"
                                       value="<c:out value='${filter.maxPrice}'/>" placeholder="Max">
                            </div>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label small" for="fCond">Product Condition</label>
                        <select id="fCond" name="condition" class="form-select form-select-sm">
                            <option value="">Any Condition</option>
                            <c:forEach var="cond" items="${conditions}">
                                <option value="${cond.name()}" ${filter.condition == cond ? 'selected' : ''}><c:out value="${cond.label}"/></option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label class="form-label small" for="fCollege">College / University</label>
                        <input id="fCollege" type="text" name="college" list="collegeOptions" class="form-control form-control-sm"
                               value="<c:out value='${filter.collegeName}'/>" placeholder="Any college">
                        <datalist id="collegeOptions">
                            <c:forEach var="col" items="${colleges}">
                                <option value="<c:out value='${col}'/>"></option>
                            </c:forEach>
                        </datalist>
                    </div>

                    <div class="mb-3">
                        <label class="form-label small" for="fCampus">Campus / Hostel Location</label>
                        <input id="fCampus" type="text" name="campus" class="form-control form-control-sm"
                               value="<c:out value='${filter.campus}'/>" placeholder="e.g. North Campus, Hostel B">
                    </div>

                    <div class="mb-3">
                        <label class="form-label small" for="fSort">Sort By</label>
                        <select id="fSort" name="sort" class="form-select form-select-sm">
                            <option value="newest" ${filter.sortBy == 'newest' ? 'selected' : ''}>Newest First</option>
                            <option value="price_asc" ${filter.sortBy == 'price_asc' ? 'selected' : ''}>Lowest Price</option>
                            <option value="price_desc" ${filter.sortBy == 'price_desc' ? 'selected' : ''}>Highest Price</option>
                        </select>
                    </div>

                    <div class="form-check mb-3">
                        <input id="fIncludeUnavail" class="form-check-input" type="checkbox" name="includeUnavailable" value="true"
                               ${filter.includeUnavailable ? 'checked' : ''}>
                        <label class="form-check-label small" for="fIncludeUnavail">
                            Include Sold, Rented &amp; Previously Listed
                        </label>
                    </div>

                    <div class="d-grid">
                        <button type="submit" class="btn btn-cr-primary btn-sm">Apply Filters</button>
                    </div>
                </form>
            </div>

            <!-- Results Grid -->
            <div class="col-lg-9">
                <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                    <div>
                        <h1 class="h4 mb-0">
                            <c:choose>
                                <c:when test="${not empty filter.query}">Results for "<c:out value="${filter.query}"/>"</c:when>
                                <c:otherwise>Discover Campus Listings</c:otherwise>
                            </c:choose>
                        </h1>
                        <div class="small text-muted">
                            <c:out value="${listings.size()}"/> item(s) found
                            <c:if test="${not filter.includeUnavailable}"> &bull; Showing AVAILABLE items only</c:if>
                        </div>
                    </div>
                    <a href="${pageContext.request.contextPath}/listings/create" class="btn btn-cr-cta btn-sm">
                        <i class="bi bi-plus-lg me-1"></i>List an Item
                    </a>
                </div>

                <c:choose>
                    <c:when test="${not empty listings}">
                        <div class="row g-3">
                            <c:forEach var="item" items="${listings}">
                                <div class="col-12 col-sm-6 col-xl-4">
                                    <c:set var="cardItem" value="${item}" scope="request"/>
                                    <jsp:include page="/WEB-INF/views/fragments/listing-card.jsp"/>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="cr-card p-5 text-center">
                            <i class="bi bi-inbox fs-1 text-muted d-block mb-2"></i>
                            <h2 class="h5">No Matching Listings</h2>
                            <p class="small text-muted mb-3">Broaden your filters or check previously listed items.</p>
                            <a href="${pageContext.request.contextPath}/search" class="btn btn-cr-outline btn-sm">Reset All Filters</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

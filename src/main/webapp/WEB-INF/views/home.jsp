<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content">
    <!-- Hero Section -->
    <section class="cr-hero">
        <div class="container">
            <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>
            <div class="row align-items-center g-4 g-lg-5">
                <div class="col-lg-6">
                    <span class="cr-tagline-pill">Give It Another Life. Keep It Within Campus.</span>
                    <h1>One Student's Unused Item. Another Student's Everyday Essential.</h1>
                    <p class="lead mb-4">
                        Buy, rent, or give away what you no longer need. A smarter and more affordable way to reuse resources within your campus.
                    </p>
                    <div class="d-flex flex-wrap gap-3 mb-4">
                        <a href="${pageContext.request.contextPath}/marketplace" class="btn btn-cr-cta btn-lg px-4">
                            <i class="bi bi-compass me-2"></i>Explore Marketplace
                        </a>
                        <a href="${pageContext.request.contextPath}/listings/create" class="btn btn-cr-outline-light btn-lg px-4">
                            <i class="bi bi-plus-circle me-2"></i>List Your Item
                        </a>
                    </div>
                    <div class="d-flex flex-wrap gap-4 small opacity-75">
                        <span><i class="bi bi-patch-check-fill text-warning me-1"></i>College ID Verified Students Only</span>
                        <span><i class="bi bi-shield-lock-fill text-warning me-1"></i>Zero Broker Fees</span>
                        <span><i class="bi bi-arrow-repeat text-warning me-1"></i>Sell, Rent &amp; Free Giveaways</span>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="cr-hero-img-wrap">
                        <img src="${pageContext.request.contextPath}/assets/images/demo/hero-campus.jpg"
                             alt="College study desk with laptop, engineering textbooks, and warm lamp overlooking campus">
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Live Platform Stats Strip -->
    <section class="cr-stat-strip">
        <div class="container">
            <div class="row text-center text-md-start g-3">
                <div class="col-6 col-md-3">
                    <div class="cr-stat-num"><c:out value="${verifiedStudentCount}"/></div>
                    <div class="cr-stat-label">Verified Campus Students</div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="cr-stat-num"><c:out value="${availableListingCount}"/></div>
                    <div class="cr-stat-label">Available Listings Right Now</div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="cr-stat-num"><c:out value="${completedReuseCount}"/></div>
                    <div class="cr-stat-label">Completed Campus Reuses</div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="cr-stat-num">₹0</div>
                    <div class="cr-stat-label">Platform Fees &bull; Manual ID Screening</div>
                </div>
            </div>
        </div>
    </section>

    <!-- Quick Search Strip -->
    <section class="py-4">
        <div class="container">
            <form action="${pageContext.request.contextPath}/search" method="get" class="cr-card p-3 p-md-4">
                <div class="row g-2 align-items-center">
                    <div class="col-md-5">
                        <label for="heroSearch" class="visually-hidden">Search products</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white border-end-0"><i class="bi bi-search text-muted"></i></span>
                            <input id="heroSearch" type="text" name="q" class="form-control border-start-0"
                                   placeholder="Search textbooks, laptops, cycles, lab coats, guitars...">
                        </div>
                    </div>
                    <div class="col-6 col-md-3">
                        <select name="category" class="form-select" aria-label="Category">
                            <option value="">All Categories</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.id}"><c:out value="${cat.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-6 col-md-2">
                        <select name="type" class="form-select" aria-label="Listing Type">
                            <option value="">Sell / Rent / Free</option>
                            <option value="SELL">For Sale</option>
                            <option value="RENT">For Rent</option>
                            <option value="GIVEAWAY">Free Giveaway</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-grid">
                        <button type="submit" class="btn btn-cr-primary">Search</button>
                    </div>
                </div>
            </form>
        </div>
    </section>

    <!-- Recently Listed Products -->
    <section class="py-4">
        <div class="container">
            <div class="cr-section-header d-flex justify-content-between align-items-end flex-wrap gap-2">
                <div>
                    <h2 class="h3 mb-1">Recently Listed Products</h2>
                    <p class="text-muted small mb-0">Available right now from verified students across campus. Sample demonstration items are clearly labeled.</p>
                </div>
                <a href="${pageContext.request.contextPath}/marketplace" class="btn btn-cr-outline btn-sm">
                    View All Available <i class="bi bi-arrow-right ms-1"></i>
                </a>
            </div>
            <c:choose>
                <c:when test="${not empty recentListings}">
                    <div class="row g-3 g-lg-4">
                        <c:forEach var="item" items="${recentListings}">
                            <div class="col-12 col-sm-6 col-lg-3">
                                <c:set var="cardItem" value="${item}" scope="request"/>
                                <jsp:include page="/WEB-INF/views/fragments/listing-card.jsp"/>
                            </div>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="cr-card p-5 text-center text-muted">
                        <i class="bi bi-box-seam fs-1 mb-2 d-block" aria-hidden="true"></i>
                        <h3 class="h6 mb-1">No Products Uploaded Yet</h3>
                        <p class="small mb-3">Buy, rent, and giveaway options appear automatically once verified students upload real items with photos and details.</p>
                        <a href="${pageContext.request.contextPath}/listings/create" class="btn btn-cr-primary btn-sm">Upload First Item</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <!-- Explore Categories -->
    <section class="py-5">
        <div class="container">
            <div class="cr-section-header d-flex justify-content-between align-items-end flex-wrap gap-2">
                <div>
                    <h2 class="h3 mb-1">Explore Categories</h2>
                    <p class="text-muted small mb-0">Everything students actually need each semester — organized for fast campus discovery.</p>
                </div>
                <a href="${pageContext.request.contextPath}/search" class="small fw-semibold">Advanced Filter &rarr;</a>
            </div>
            <div class="row g-3">
                <c:forEach var="cat" items="${categories}">
                    <div class="col-6 col-md-4 col-lg-3">
                        <a href="${pageContext.request.contextPath}/search?category=${cat.id}" class="cr-cat-tile h-100">
                            <span class="cr-cat-icon"><i class="bi ${cat.iconName}"></i></span>
                            <div class="overflow-hidden">
                                <div class="fw-semibold small text-truncate"><c:out value="${cat.name}"/></div>
                                <div class="text-muted" style="font-size:0.76rem;"><c:out value="${cat.activeListingCount}"/> available</div>
                            </div>
                        </a>
                    </div>
                </c:forEach>
            </div>
        </div>
    </section>

    <!-- How Campus Reuse Works -->
    <section class="py-5 bg-white border-top border-bottom" style="border-color: var(--cr-border) !important;">
        <div class="container">
            <div class="text-center mb-5">
                <h2 class="h3 mb-2">How Campus Reuse Works</h2>
                <p class="text-muted mb-0">Built for safe, accountable handovers inside your college community.</p>
            </div>
            <div class="row g-4">
                <div class="col-md-4">
                    <div class="cr-card p-4 h-100">
                        <div class="d-inline-flex align-items-center justify-content-center rounded mb-3"
                             style="width:44px;height:44px;background:var(--cr-forest);color:var(--cr-yellow);font-weight:700;">01</div>
                        <h3 class="h5">Verify Your Student ID</h3>
                        <p class="small text-muted mb-0">
                            Register with your college email and upload your official Student ID card.
                            Our admins manually review IDs in private storage before unlocking marketplace publishing.
                        </p>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="cr-card p-4 h-100">
                        <div class="d-inline-flex align-items-center justify-content-center rounded mb-3"
                             style="width:44px;height:44px;background:var(--cr-forest);color:var(--cr-yellow);font-weight:700;">02</div>
                        <h3 class="h5">Sell, Rent, or Give Away</h3>
                        <p class="small text-muted mb-0">
                            List textbooks, electronics, calculators, hostel gear, or cycles in minutes.
                            Set daily/weekly/monthly rental terms or offer graduating items free to juniors.
                        </p>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="cr-card p-4 h-100">
                        <div class="d-inline-flex align-items-center justify-content-center rounded mb-3"
                             style="width:44px;height:44px;background:var(--cr-forest);color:var(--cr-yellow);font-weight:700;">03</div>
                        <h3 class="h5">Reserve &amp; Hand Over on Campus</h3>
                        <p class="small text-muted mb-0">
                            Accept one request to reserve the item safely—blocking conflicting claims—then meet
                            at the library or hostel lobby and mark the handover complete.
                        </p>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Why Reuse Matters & Verified Community & Sustainability -->
    <section class="py-5">
        <div class="container">
            <div class="row g-4">
                <div class="col-lg-4">
                    <div class="cr-card p-4 h-100">
                        <i class="bi bi-wallet2 fs-2 mb-3 d-block" style="color:var(--cr-forest);"></i>
                        <h3 class="h5">Why Reuse Matters</h3>
                        <p class="small text-muted mb-0">
                            Students spend thousands every semester on single-course books, drawing boards, lab coats,
                            and dorm appliances that sit idle after exams. Campus Reuse keeps money in students' pockets
                            and essentials circulating across batches.
                        </p>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="cr-card p-4 h-100">
                        <i class="bi bi-patch-check fs-2 mb-3 d-block" style="color:var(--cr-forest);"></i>
                        <h3 class="h5">Verified Student Community</h3>
                        <p class="small text-muted mb-0">
                            Unlike anonymous classifieds, every seller, lender, and buyer on Campus Reuse is verified via
                            their college ID card. Private contact details stay hidden unless you explicitly opt in, and
                            in-app messaging keeps every conversation accountable.
                        </p>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="cr-card p-4 h-100">
                        <i class="bi bi-tree fs-2 mb-3 d-block" style="color:var(--cr-forest);"></i>
                        <h3 class="h5">Sustainability Benefits</h3>
                        <p class="small text-muted mb-0">
                            Every textbook, laptop, cycle, and dorm lamp reused on campus avoids manufacturing emissions,
                            cuts shipping waste to zero, and prevents end-of-semester hostel move-out landfills.
                        </p>
                    </div>
                </div>
            </div>
        </div>
    </section>
</main>

<!-- SEO Structured Data: Organization & WebSite SearchAction -->
<script type="application/ld+json">
{
  "@context": "https://schema.org",
  "@type": "WebSite",
  "name": "Campus Reuse",
  "url": "<c:out value='${seoBaseUrl}'/>/",
  "description": "<c:out value='${seoDescription}'/>",
  "potentialAction": {
    "@type": "SearchAction",
    "target": "<c:out value='${seoBaseUrl}'/>/search?q={search_term_string}",
    "query-input": "required name=search_term_string"
  }
}
</script>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

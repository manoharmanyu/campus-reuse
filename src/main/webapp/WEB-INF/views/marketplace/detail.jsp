<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content" class="py-4">
    <div class="container">
        <jsp:include page="/WEB-INF/views/fragments/alerts.jsp"/>

        <nav aria-label="breadcrumb" class="mb-3 small">
            <ol class="breadcrumb mb-0">
                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/marketplace">Marketplace</a></li>
                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/search?category=${listing.categoryId}"><c:out value="${listing.categoryName}"/></a></li>
                <li class="breadcrumb-item active" aria-current="page"><c:out value="${listing.title}"/></li>
            </ol>
        </nav>

        <div class="row g-4">
            <!-- Left: Product Gallery & Description -->
            <div class="col-lg-7">
                <div class="cr-card p-3 p-md-4 mb-4">
                    <div class="position-relative mb-3">
                        <c:choose>
                            <c:when test="${not empty listing.images}">
                                <img id="galleryMainImg"
                                     src="${pageContext.request.contextPath}${listing.images[0].imagePath}"
                                     alt="<c:out value='${listing.title}'/>" class="cr-gallery-main">
                            </c:when>
                            <c:otherwise>
                                <img id="galleryMainImg"
                                     src="${pageContext.request.contextPath}/assets/images/demo/demo-textbooks.jpg"
                                     alt="<c:out value='${listing.title}'/>" class="cr-gallery-main">
                            </c:otherwise>
                        </c:choose>
                        <c:if test="${listing.demo}">
                            <span class="cr-demo-tag">Sample Demonstration Listing</span>
                        </c:if>
                    </div>

                    <c:if test="${listing.images.size() > 1}">
                        <div class="d-flex gap-2 flex-wrap">
                            <c:forEach var="img" items="${listing.images}" varStatus="st">
                                <img src="${pageContext.request.contextPath}${img.imagePath}"
                                     alt="<c:out value='${listing.title}'/> — photo ${st.count}"
                                     role="button" tabindex="0" aria-pressed="${st.first ? 'true' : 'false'}"
                                     class="cr-gallery-thumb ${st.first ? 'active' : ''}">
                            </c:forEach>
                        </div>
                    </c:if>
                </div>

                <div class="cr-card p-4">
                    <h2 class="h5 mb-3">Product Description</h2>
                    <p style="white-space: pre-line;"><c:out value="${listing.description}"/></p>

                    <c:if test="${listing.listingType.name() == 'RENT'}">
                        <div class="p-3 rounded mt-3" style="background: var(--cr-ivory); border: 1px solid var(--cr-border);">
                            <h3 class="h6 mb-2"><i class="bi bi-calendar-check me-1"></i>Rental Terms &amp; Deposit</h3>
                            <div class="small mb-1"><strong>Rate Structure:</strong> <c:out value="${listing.priceDisplay}"/></div>
                            <c:if test="${not empty listing.securityDeposit and listing.securityDeposit > 0}">
                                <div class="small mb-1"><strong>Refundable Security Deposit:</strong> ₹<fmt:formatNumber value="${listing.securityDeposit}" maxFractionDigits="0"/></div>
                            </c:if>
                            <c:if test="${not empty listing.rentalTerms}">
                                <div class="small mt-2"><strong>Owner Terms:</strong> <c:out value="${listing.rentalTerms}"/></div>
                            </c:if>
                        </div>
                    </c:if>

                    <hr class="my-4">
                    <div class="row g-3 small text-muted">
                        <div class="col-6 col-md-4"><strong>Category:</strong><br><c:out value="${listing.categoryName}"/></div>
                        <c:if test="${not empty listing.brandModel}">
                            <div class="col-6 col-md-4"><strong>Brand / Model:</strong><br><c:out value="${listing.brandModel}"/></div>
                        </c:if>
                        <div class="col-6 col-md-4"><strong>Condition:</strong><br><c:out value="${listing.productCondition.label}"/></div>
                        <c:if test="${not empty listing.itemAgeUsage}">
                            <div class="col-6 col-md-4"><strong>Age / Usage:</strong><br><c:out value="${listing.itemAgeUsage}"/></div>
                        </c:if>
                        <div class="col-6 col-md-4"><strong>Listed On:</strong><br><fmt:formatDate value="${listing.createdAt}" pattern="dd MMM yyyy"/></div>
                        <div class="col-6 col-md-4"><strong>Campus Pickup:</strong><br><c:out value="${listing.locationCampus}"/></div>
                        <div class="col-6 col-md-4"><strong>College:</strong><br><c:out value="${listing.collegeName}"/></div>
                        <div class="col-6 col-md-4"><strong>Views:</strong><br><c:out value="${listing.viewCount}"/></div>
                    </div>
                </div>
            </div>

            <!-- Right: Price, Status, Contextual Action & Seller Card -->
            <div class="col-lg-5">
                <div class="cr-card p-4 mb-4">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <span class="cr-badge ${listing.listingType.name() == 'GIVEAWAY' ? 'cr-badge-verified' : 'cr-badge-pending'}">
                            <c:choose>
                                <c:when test="${listing.listingType.name() == 'GIVEAWAY'}">FREE / GIVEAWAY</c:when>
                                <c:when test="${listing.listingType.name() == 'RENT'}">RENTAL</c:when>
                                <c:otherwise>FOR SALE</c:otherwise>
                            </c:choose>
                        </span>
                        <c:choose>
                            <c:when test="${listing.available}">
                                <span class="cr-badge cr-badge-verified"><i class="bi bi-check-circle-fill"></i> Available</span>
                            </c:when>
                            <c:otherwise>
                                <span class="cr-badge cr-badge-error"><i class="bi bi-lock-fill"></i> <c:out value="${listing.status.label}"/></span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <h1 class="h3 mb-2"><c:out value="${listing.title}"/></h1>
                    <div class="fs-3 fw-bold brand-font mb-1" style="color: var(--cr-forest);">
                        <c:out value="${listing.priceDisplay}"/>
                    </div>
                    <div class="small text-muted mb-3">
                        <i class="bi bi-check2-circle me-1" aria-hidden="true"></i>₹0 platform fee &bull; Direct on-campus handover (<a href="${pageContext.request.contextPath}/refund-policy" class="text-decoration-underline">Fee &amp; Refund Policy</a>)
                    </div>

                    <div class="d-flex gap-2 mb-4">
                        <button type="button" class="cr-save-btn js-save-listing ${listing.savedByCurrentUser ? 'saved' : ''}"
                                data-listing-id="${listing.id}">
                            <i class="bi ${listing.savedByCurrentUser ? 'bi-bookmark-fill' : 'bi-bookmark'} me-1"></i>
                            <span class="save-label">${listing.savedByCurrentUser ? 'Saved' : 'Save'}</span>
                        </button>
                        <c:if test="${not empty currentUser and not isOwner}">
                            <button type="button" class="btn btn-sm btn-outline-danger" data-bs-toggle="modal" data-bs-target="#reportModal">
                                <i class="bi bi-flag me-1"></i>Report
                            </button>
                        </c:if>
                    </div>

                    <!-- Contextual Transaction / Request Controls (Rendered ONLY for real uploaded products with photos) -->
                    <c:choose>
                        <c:when test="${isOwner}">
                            <div class="alert cr-alert-warning small mb-3">This is your listing.</div>
                            <div class="d-flex gap-2 flex-wrap">
                                <c:if test="${listing.available or listing.status.name() == 'UNAVAILABLE'}">
                                    <a href="${pageContext.request.contextPath}/listings/edit?id=${listing.id}" class="btn btn-cr-primary btn-sm">Edit Listing</a>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/my-listings" class="btn btn-cr-outline btn-sm">Manage in My Listings</a>
                            </div>
                        </c:when>
                        <c:when test="${not listing.buyProvisionEnabled}">
                            <c:if test="${not listing.available}">
                                <div class="alert cr-alert-error mb-3">
                                    <strong>Item <c:out value="${listing.status.label}"/>.</strong>
                                    This listing is no longer accepting new purchase, rental, or claim requests.
                                </div>
                                <button type="button" class="btn btn-secondary w-100" disabled>
                                    <c:out value="${listing.status.label}"/> — Requests Disabled
                                </button>
                            </c:if>
                        </c:when>
                        <c:when test="${empty currentUser}">
                            <p class="small text-muted mb-3">Sign in with a verified student account to request or message the owner.</p>
                            <a href="${pageContext.request.contextPath}/login?next=/listing?id=${listing.id}" class="btn btn-cr-primary w-100">Sign In to Continue</a>
                        </c:when>
                        <c:when test="${not currentUser.verified}">
                            <div class="alert cr-alert-warning small mb-3">
                                Only <strong>Verified Students</strong> can initiate marketplace requests.
                            </div>
                            <a href="${pageContext.request.contextPath}/verification" class="btn btn-cr-outline w-100">Check Verification Status</a>
                        </c:when>
                        <c:when test="${listing.listingType.name() == 'SELL'}">
                            <form method="post" action="${pageContext.request.contextPath}/requests/create" class="needs-validation" novalidate data-guard-submit>
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <input type="hidden" name="listingId" value="${listing.id}">
                                <div class="mb-2">
                                    <label class="form-label small" for="offerPrice">Your Offer Price (₹)</label>
                                    <input id="offerPrice" type="number" name="offeredPrice" class="form-control form-control-sm"
                                           min="1" step="1" value="<fmt:formatNumber value='${listing.price}' groupingUsed='false' maxFractionDigits='0'/>" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label small" for="buyMsg">Message to Seller</label>
                                    <textarea id="buyMsg" name="message" rows="2" class="form-control form-control-sm" required
                                              placeholder="Hi! Is this available to pick up near the library today?"></textarea>
                                </div>
                                <button type="submit" class="btn btn-cr-cta w-100 mb-2">
                                    <i class="bi bi-bag-check me-1"></i>Send Buy Request
                                </button>
                            </form>
                            <a href="${pageContext.request.contextPath}/messages?peer=${listing.sellerId}&listing=${listing.id}" class="btn btn-cr-outline w-100 btn-sm">
                                <i class="bi bi-chat-dots me-1"></i>Message Seller Directly
                            </a>
                        </c:when>
                        <c:when test="${listing.listingType.name() == 'RENT'}">
                            <form method="post" action="${pageContext.request.contextPath}/rentals/create" class="needs-validation" novalidate data-guard-submit>
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <input type="hidden" name="listingId" value="${listing.id}">
                                <input type="hidden" name="durationType" value="${listing.rentalDurationType.name()}">
                                <div class="row g-2 mb-2">
                                    <div class="col-6">
                                        <label class="form-label small" for="startDate">Start Date *</label>
                                        <input id="startDate" type="date" name="startDate" class="form-control form-control-sm" required>
                                    </div>
                                    <div class="col-6">
                                        <label class="form-label small" for="returnDate">Expected Return *</label>
                                        <input id="returnDate" type="date" name="expectedReturnDate" class="form-control form-control-sm" required>
                                    </div>
                                </div>
                                <div class="mb-2">
                                    <label class="form-label small" for="durCount">Number of <c:out value="${listing.rentalDurationType.label}"/> units *</label>
                                    <input id="durCount" type="number" name="durationCount" min="1" max="90" value="1" class="form-control form-control-sm" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label small" for="rentMsg">Rental Note</label>
                                    <textarea id="rentMsg" name="message" rows="2" class="form-control form-control-sm" required
                                              placeholder="Briefly share when you can pick up and return the item."></textarea>
                                </div>
                                <button type="submit" class="btn btn-cr-cta w-100 mb-2">
                                    <i class="bi bi-calendar2-check me-1"></i>Request Rental
                                </button>
                            </form>
                            <a href="${pageContext.request.contextPath}/messages?peer=${listing.sellerId}&listing=${listing.id}" class="btn btn-cr-outline w-100 btn-sm">
                                <i class="bi bi-chat-dots me-1"></i>Ask Owner a Question
                            </a>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${pageContext.request.contextPath}/requests/create" class="needs-validation" novalidate data-guard-submit>
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <input type="hidden" name="listingId" value="${listing.id}">
                                <div class="mb-3">
                                    <label class="form-label small" for="claimMsg">Claim Request Note</label>
                                    <textarea id="claimMsg" name="message" rows="2" class="form-control form-control-sm" required
                                              placeholder="Let the student know when you can collect this giveaway item."></textarea>
                                </div>
                                <button type="submit" class="btn btn-cr-cta w-100 mb-2">
                                    <i class="bi bi-gift me-1"></i>Request Free Giveaway Item
                                </button>
                            </form>
                            <a href="${pageContext.request.contextPath}/messages?peer=${listing.sellerId}&listing=${listing.id}" class="btn btn-cr-outline w-100 btn-sm">
                                <i class="bi bi-chat-dots me-1"></i>Message Owner
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Seller Profile Card (Shown ONLY to signed-in users; contact details privacy-protected) -->
                <c:if test="${not empty currentUser and not empty seller}">
                    <div class="cr-card p-4">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <div>
                                <h2 class="h6 mb-1">
                                    <a href="${pageContext.request.contextPath}/profile?id=${seller.id}">
                                        <c:out value="${seller.fullName}"/>
                                    </a>
                                </h2>
                                <div class="small text-muted">
                                    <c:out value="${seller.department}"/> &bull; <c:out value="${seller.academicYear}"/>
                                </div>
                                <div class="small text-muted"><c:out value="${seller.collegeName}"/></div>
                            </div>
                            <c:if test="${seller.verified}">
                                <span class="cr-badge cr-badge-verified"><i class="bi bi-patch-check-fill"></i> Verified</span>
                            </c:if>
                        </div>

                        <c:if test="${sellerAvgRating > 0}">
                            <div class="small fw-semibold mb-2" style="color: var(--cr-forest);">
                                <i class="bi bi-star-fill text-warning me-1"></i>
                                <fmt:formatNumber value="${sellerAvgRating}" maxFractionDigits="1"/> / 5.0
                                (<c:out value="${sellerReviews.size()}"/> review(s))
                            </div>
                        </c:if>

                        <div class="small mt-3 pt-3 border-top">
                            <div class="text-muted mb-1"><strong>Contact Privacy:</strong></div>
                            <c:if test="${canSeeEmail}">
                                <div><i class="bi bi-envelope me-1"></i><c:out value="${seller.collegeEmail}"/></div>
                            </c:if>
                            <c:if test="${canSeePhone}">
                                <div><i class="bi bi-telephone me-1"></i><c:out value="${seller.mobileNumber}"/></div>
                            </c:if>
                            <c:if test="${not canSeeEmail and not canSeePhone}">
                                <div class="text-muted"><i class="bi bi-shield-lock me-1"></i>Private email &amp; phone hidden by student preference. Use in-app messaging.</div>
                            </c:if>
                        </div>
                    </div>
                </c:if>
            </div>
        </div>
    </div>
</main>

<!-- Report Listing Modal -->
<c:if test="${not empty currentUser and not isOwner}">
    <div class="modal fade" id="reportModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog">
            <form method="post" action="${pageContext.request.contextPath}/reports/create" class="modal-content" data-guard-submit>
                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                <input type="hidden" name="listingId" value="${listing.id}">
                <input type="hidden" name="userId" value="${listing.sellerId}">
                <div class="modal-header">
                    <h5 class="modal-title">Report Listing</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label">Reason *</label>
                        <select name="reason" class="form-select" required>
                            <option value="">Select reason</option>
                            <option value="Prohibited or unsafe item">Prohibited or unsafe item</option>
                            <option value="Misleading description or price">Misleading description or price</option>
                            <option value="Suspected scam or impersonation">Suspected scam or impersonation</option>
                            <option value="Duplicate or spam listing">Duplicate or spam listing</option>
                            <option value="Already sold but still listed">Already sold but still listed</option>
                        </select>
                    </div>
                    <div class="mb-2">
                        <label class="form-label">Additional Details</label>
                        <textarea name="details" rows="3" class="form-control" maxlength="800"
                                  placeholder="Provide helpful context for our campus moderators..."></textarea>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary btn-sm" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-cr-danger btn-sm">Submit Report</button>
                </div>
            </form>
        </div>
    </div>
</c:if>

<!-- SEO Structured Data (JSON-LD Product & Offer Schema) -->
<script type="application/ld+json">
{
  "@context": "https://schema.org",
  "@type": "Product",
  "name": "<c:out value='${listing.title}'/>",
  "description": "<c:out value='${seoDescription}'/>",
  "category": "<c:out value='${listing.categoryName}'/>",
  "image": "<c:out value='${seoOgImage}'/>",
  "offers": {
    "@type": "Offer",
    "priceCurrency": "INR",
    "price": "<fmt:formatNumber value='${listing.price}' groupingUsed='false' maxFractionDigits='2'/>",
    "availability": "${listing.buyProvisionEnabled ? 'https://schema.org/InStock' : 'https://schema.org/OutOfStock'}",
    "url": "<c:out value='${seoCanonicalUrl}'/>"
  }
}
</script>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

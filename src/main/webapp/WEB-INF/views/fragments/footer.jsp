<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<footer class="cr-footer" role="contentinfo">
    <div class="container">
        <div class="row g-4">
            <div class="col-lg-4">
                <div class="d-flex align-items-center gap-2 mb-3">
                    <span class="cr-brand-mark" aria-hidden="true">CR</span>
                    <span class="fw-bold fs-5 text-white brand-font">Campus Reuse</span>
                </div>
                <p class="small mb-2 text-white"><strong>Give It Another Life. Keep It Within Campus.</strong></p>
                <p class="small mb-2" style="color: rgba(247, 244, 233, 0.88);">
                    Operated by <strong>Campus Reuse Student Marketplace Initiative</strong><br>
                    Student Activities Center, Room 204, University Innovation Hub<br>
                    Support: <a href="mailto:support@campusreuse.edu">support@campusreuse.edu</a> &bull;
                    Privacy: <a href="mailto:privacy@campusreuse.edu">privacy@campusreuse.edu</a>
                </p>
            </div>
            <div class="col-6 col-lg-2">
                <h6>Marketplace</h6>
                <ul class="list-unstyled d-grid gap-2 small">
                    <li><a href="${pageContext.request.contextPath}/marketplace">Browse All</a></li>
                    <li><a href="${pageContext.request.contextPath}/search?type=SELL">Buy Items</a></li>
                    <li><a href="${pageContext.request.contextPath}/search?type=RENT">Rent Equipment</a></li>
                    <li><a href="${pageContext.request.contextPath}/search?type=GIVEAWAY">Free Giveaways</a></li>
                </ul>
            </div>
            <div class="col-6 col-lg-3">
                <h6>Student Account</h6>
                <ul class="list-unstyled d-grid gap-2 small">
                    <li><a href="${pageContext.request.contextPath}/register">Student Registration</a></li>
                    <li><a href="${pageContext.request.contextPath}/verification">ID Verification Status</a></li>
                    <li><a href="${pageContext.request.contextPath}/dashboard">Student Dashboard</a></li>
                    <li><a href="${pageContext.request.contextPath}/profile/edit">Privacy &amp; Data Deletion</a></li>
                    <li><a href="${pageContext.request.contextPath}/admin/login">Administrator Portal</a></li>
                </ul>
            </div>
            <div class="col-lg-3">
                <h6>Policies &amp; Support</h6>
                <ul class="list-unstyled d-grid gap-2 small">
                    <li><a href="${pageContext.request.contextPath}/help">Help &amp; Campus Safety</a></li>
                    <li><a href="${pageContext.request.contextPath}/privacy">Privacy &amp; ID Retention Policy</a></li>
                    <li><a href="${pageContext.request.contextPath}/terms">Terms &amp; Conditions</a></li>
                    <li><a href="${pageContext.request.contextPath}/refund-policy">Refund, Deposit &amp; Fee Policy</a></li>
                    <li><a href="${pageContext.request.contextPath}/cookie-policy">Cookie Policy</a></li>
                </ul>
            </div>
        </div>
        <hr class="border-light opacity-25 my-4">
        <div class="d-flex flex-column flex-sm-row justify-content-between align-items-center gap-2 small" style="color: rgba(247, 244, 233, 0.85);">
            <span>&copy; 2026 Campus Reuse Student Marketplace Initiative. Zero platform fees &bull; Zero ad trackers.</span>
            <span>Fonts: Inter &amp; DM Sans (SIL OFL 1.1) &bull; UI: Bootstrap 5 (MIT)</span>
        </div>
    </div>
</footer>

<!-- Essential Cookie Notice Banner (Zero Dark Patterns, Keyboard Accessible) -->
<div id="crCookieBanner" class="cr-cookie-banner d-none" role="region" aria-label="Essential cookie notice">
    <div class="d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3">
        <div class="small">
            <strong>Essential Cookies Only:</strong> Campus Reuse uses only a strictly necessary session cookie (<code>CR_SESSION_ID</code>) for secure login and CSRF protection. We use zero advertising or third-party tracking cookies.
            <a href="${pageContext.request.contextPath}/cookie-policy">Read Cookie Policy</a>.
        </div>
        <div class="d-flex gap-2 flex-shrink-0">
            <button id="crCookieAcceptBtn" type="button" class="btn btn-cr-cta btn-sm">Got It</button>
            <a id="crCookieDismissBtn" href="${pageContext.request.contextPath}/cookie-policy" class="btn btn-cr-outline-light btn-sm">Cookie Details</a>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
        integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz"
        crossorigin="anonymous"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content" class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-lg-9">
                <div class="cr-card p-4 p-md-5">
                    <h1 class="h2 mb-2">Terms &amp; Conditions</h1>
                    <p class="small text-muted mb-4">Effective Date: 2026 &bull; Campus Reuse Student Marketplace Initiative</p>

                    <h2 class="h5">1. Eligibility &amp; Student Verification</h2>
                    <p class="small">Campus Reuse is exclusively for currently enrolled college and university students aged 18+ (or 16–17 with verified parent/guardian consent for university enrollment). Publishing listings and initiating transactions requires administrator verification of an authentic college Student ID card.</p>

                    <h2 class="h5 mt-4">2. Honest Listings, Availability &amp; Zero Hidden Fees</h2>
                    <p class="small">Sellers and lenders must accurately describe condition, pricing, and rental terms. Campus Reuse charges ₹0 platform fees and 0% commission. Once an item is sold, rented, or given away, owners must confirm handover promptly so inventory status remains accurate. See our <a href="${pageContext.request.contextPath}/refund-policy" class="text-decoration-underline">Refund, Deposit &amp; Fee Policy</a>.</p>

                    <h2 class="h5 mt-4">3. Rentals &amp; Refundable Deposits</h2>
                    <p class="small">Both lender and renter agree to the start date, expected return date, rental rate, and any explicitly listed security deposit before handover. Listings remain marked RENTED during active rentals and return to AVAILABLE only when the owner confirms return.</p>

                    <h2 class="h5 mt-4">4. Prohibited Items &amp; Community Conduct</h2>
                    <p class="small">Counterfeit IDs, hazardous materials, weapons, stolen goods, academic cheating services, fake reviews, spam, and harassment are strictly prohibited and result in immediate account suspension.</p>

                    <hr class="my-4">
                    <p class="small text-muted mb-0">
                        <strong>Business &amp; Operator Contact:</strong> Campus Reuse Student Marketplace Initiative &bull; Student Activities Center, Room 204, University Innovation Hub &bull; Support: <a href="mailto:support@campusreuse.edu">support@campusreuse.edu</a> &bull; Privacy: <a href="mailto:privacy@campusreuse.edu">privacy@campusreuse.edu</a>
                    </p>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

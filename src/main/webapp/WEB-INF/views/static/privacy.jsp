<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content" class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-lg-9">
                <div class="cr-card p-4 p-md-5">
                    <h1 class="h2 mb-2">Privacy Policy &amp; Student ID Data Protection</h1>
                    <p class="small text-muted mb-4">Effective Date: 2026 &bull; Campus Reuse Student Marketplace Initiative</p>

                    <h2 class="h5">1. Data Minimization — What We Collect</h2>
                    <p class="small">We collect only the minimum information required to verify campus enrollment and operate safe peer-to-peer listings: full name, college email, mobile number, college/department/degree/year, student roll number, and an official Student ID card. Providing a personal recovery email is completely optional.</p>

                    <h2 class="h5 mt-4">2. Student ID Storage, Access &amp; 90-Day Retention</h2>
                    <p class="small">Uploaded Student ID cards are verified by binary file signature, renamed with random server-side UUIDs, and stored strictly outside public web directories. Only authorized administrators can inspect them through an audit-logged endpoint. Verified ID files are purged automatically after 90 days (or immediately upon your deletion request).</p>

                    <h2 class="h5 mt-4">3. Age Eligibility &amp; Minors' Data Protection</h2>
                    <p class="small">Campus Reuse is strictly for enrolled college and university students aged 18 or older (or 16–17 with verified parent/guardian consent for university enrollment). We do not knowingly collect personal information from children under 16. If a parent or guardian believes a minor registered without consent, email <a href="mailto:privacy@campusreuse.edu" class="text-decoration-underline">privacy@campusreuse.edu</a> for immediate permanent erasure.</p>

                    <h2 class="h5 mt-4">4. Contact Privacy &amp; Email Unsubscribe Rights</h2>
                    <p class="small">Your phone number, email, and optional email notifications are <strong>off by default</strong>. You may toggle preferences anytime in <a href="${pageContext.request.contextPath}/profile/edit" class="text-decoration-underline">Account &amp; Privacy Settings</a> or opt out instantly using the one-click unsubscribe link included in every non-essential email.</p>

                    <h2 class="h5 mt-4">5. Right to Permanent Data Deletion</h2>
                    <p class="small">You can request permanent erasure of your personal details, active listings, and Student ID documents directly from <a href="${pageContext.request.contextPath}/profile/edit" class="text-decoration-underline">Account &amp; Privacy Settings</a> (no dark patterns or hoops) or by emailing <a href="mailto:privacy@campusreuse.edu" class="text-decoration-underline">privacy@campusreuse.edu</a>.</p>

                    <h2 class="h5 mt-4">6. Third-Party Services &amp; Zero Ad Trackers</h2>
                    <p class="small">We do not sell student data or load third-party ad/analytics SDKs. Static UI frameworks (Bootstrap 5, Bootstrap Icons) load via jsDelivr with Subresource Integrity (SRI) verification, and open-source fonts (Inter &amp; DM Sans, SIL OFL 1.1) load via Google Fonts. See our <a href="${pageContext.request.contextPath}/cookie-policy" class="text-decoration-underline">Cookie Policy</a>.</p>

                    <hr class="my-4">
                    <p class="small text-muted mb-0">
                        <strong>Data Controller / Business Details:</strong> Campus Reuse Student Marketplace Initiative &bull; Student Activities Center, Room 204, University Innovation Hub &bull; Data Protection Contact: <a href="mailto:privacy@campusreuse.edu">privacy@campusreuse.edu</a>
                    </p>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

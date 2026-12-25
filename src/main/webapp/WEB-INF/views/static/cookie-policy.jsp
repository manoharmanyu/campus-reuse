<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main id="main-content" class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-lg-9">
                <div class="cr-card p-4 p-md-5">
                    <h1 class="h2 mb-2">Cookie Policy</h1>
                    <p class="small text-muted mb-4">Effective Date: 2026 &bull; Essential Cookies Only &bull; Zero Ad Trackers</p>

                    <p class="small">Campus Reuse respects student privacy. We use <strong>only strictly necessary technical cookies</strong> required to keep your session secure and prevent Cross-Site Request Forgery (CSRF). We do <strong>not</strong> deploy third-party advertising pixels, behavioral analytics trackers, or cross-site marketing cookies.</p>

                    <div class="table-responsive my-4">
                        <table class="table cr-table">
                            <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Type</th>
                                    <th>Purpose</th>
                                    <th>Retention &amp; Security Flags</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr>
                                    <td><code>CR_SESSION_ID</code></td>
                                    <td>Strictly Necessary (HTTP Cookie)</td>
                                    <td>Maintains your authenticated login session and server-side CSRF synchronizer token.</td>
                                    <td>30 minutes of inactivity; <code>HttpOnly</code>, <code>SameSite=Lax</code>, <code>Secure</code> over HTTPS.</td>
                                </tr>
                                <tr>
                                    <td><code>cr_cookie_notice</code></td>
                                    <td>Preference (<code>localStorage</code>)</td>
                                    <td>Remembers that you dismissed the essential cookie notice banner so we do not repeatedly prompt you.</td>
                                    <td>Stored locally in your browser; never transmitted to third parties.</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>

                    <h2 class="h5">Third-Party Resources</h2>
                    <p class="small">We load Bootstrap 5 CSS/JS and Bootstrap Icons from jsDelivr with Subresource Integrity (SRI) verification, and open-source web fonts (Inter &amp; DM Sans, SIL OFL 1.1) from Google Fonts. No third-party tracking SDKs are included.</p>

                    <h2 class="h5 mt-4">Managing Cookies</h2>
                    <p class="small mb-0">You can clear or block cookies in your browser settings at any time; note that blocking <code>CR_SESSION_ID</code> will prevent signing in or submitting protected forms.</p>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

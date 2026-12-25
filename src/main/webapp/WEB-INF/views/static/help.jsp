<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

<main class="py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-lg-9">
                <div class="cr-card p-4 p-md-5">
                    <h1 class="h2 mb-3">Help, Safety &amp; Support</h1>
                    <p class="small text-muted mb-4">Everything you need for smooth, safe campus transactions.</p>

                    <div class="accordion" id="helpAccordion">
                        <div class="accordion-item">
                            <h2 class="accordion-header"><button class="accordion-button" type="button" data-bs-toggle="collapse" data-bs-target="#faq1">How long does Student ID verification take?</button></h2>
                            <div id="faq1" class="accordion-collapse collapse show" data-bs-parent="#helpAccordion">
                                <div class="accordion-body small">Administrators review Student ID submissions promptly. Once approved, your dashboard badge switches to Verified Student and listing creation unlocks automatically.</div>
                            </div>
                        </div>
                        <div class="accordion-item">
                            <h2 class="accordion-header"><button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#faq2">Where should we meet for campus handovers?</button></h2>
                            <div id="faq2" class="accordion-collapse collapse" data-bs-parent="#helpAccordion">
                                <div class="accordion-body small">Always meet in well-lit, public campus locations such as the Central Library lobby, Academic Block foyer, or Student Union during daytime hours. Inspect electronics or bicycles before confirming handover.</div>
                            </div>
                        </div>
                        <div class="accordion-item">
                            <h2 class="accordion-header"><button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#faq3">What happens if a reservation expires?</button></h2>
                            <div id="faq3" class="accordion-collapse collapse" data-bs-parent="#helpAccordion">
                                <div class="accordion-body small">Accepted purchase or giveaway reservations hold an item for 24 hours. If handover is not confirmed before timeout, the system automatically releases the listing back to AVAILABLE so other students can request it.</div>
                            </div>
                        </div>
                        <div class="accordion-item">
                            <h2 class="accordion-header"><button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#faq4">How do I report a suspicious listing or student?</button></h2>
                            <div id="faq4" class="accordion-collapse collapse" data-bs-parent="#helpAccordion">
                                <div class="accordion-body small">Click the <strong>Report</strong> button on any product detail page to alert our campus moderation team directly. All reports are tracked in the Admin Dashboard.</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>

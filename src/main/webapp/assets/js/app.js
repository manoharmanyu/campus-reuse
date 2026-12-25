/* Campus Reuse — Client-side validation, AJAX actions, and UI behaviors */
(function () {
    'use strict';

    function getCsrfToken() {
        const meta = document.querySelector('meta[name="csrf-token"]');
        return meta ? meta.getAttribute('content') : '';
    }

    function getContextPath() {
        const meta = document.querySelector('meta[name="ctx-path"]');
        return meta ? meta.getAttribute('content') : '';
    }

    // 1. Duplicate submission protection & loading state on forms
    document.querySelectorAll('form[data-guard-submit]').forEach(function (form) {
        form.addEventListener('submit', function (e) {
            if (!form.checkValidity()) {
                e.preventDefault();
                e.stopPropagation();
                form.classList.add('was-validated');
                return;
            }
            if (form.dataset.submitting === 'true') {
                e.preventDefault();
                return;
            }
            form.dataset.submitting = 'true';
            const btn = form.querySelector('button[type="submit"]');
            if (btn) {
                btn.disabled = true;
                btn.dataset.originalText = btn.innerHTML;
                btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Processing...';
            }
        });
    });

    // 2. Password match client-side check on registration/reset forms
    document.querySelectorAll('input[data-match-target]').forEach(function (confirmInput) {
        const targetSelector = confirmInput.getAttribute('data-match-target');
        const passwordInput = document.querySelector(targetSelector);
        if (!passwordInput) return;

        function syncValidity() {
            if (confirmInput.value && passwordInput.value !== confirmInput.value) {
                confirmInput.setCustomValidity('Passwords do not match.');
            } else {
                confirmInput.setCustomValidity('');
            }
        }
        passwordInput.addEventListener('input', syncValidity);
        confirmInput.addEventListener('input', syncValidity);
    });

    // 3. Dynamic Sell / Rent / Giveaway fields on Create & Edit Listing pages
    const listingTypeInputs = document.querySelectorAll('input[name="listingType"], select[name="listingType"]');
    function updateListingTypeFields() {
        const checkedRadio = document.querySelector('input[name="listingType"]:checked');
        const selectEl = document.querySelector('select[name="listingType"]');
        const type = checkedRadio ? checkedRadio.value : (selectEl ? selectEl.value : null);
        if (!type) return;

        const priceGroup = document.getElementById('priceFieldGroup');
        const priceInput = document.getElementById('priceInput');
        const priceLabel = document.getElementById('priceFieldLabel');
        const rentGroup = document.getElementById('rentFieldsGroup');
        const giveawayNotice = document.getElementById('giveawayNotice');
        const durSelect = document.getElementById('rentalDurationType');

        if (type === 'GIVEAWAY') {
            if (priceGroup) priceGroup.classList.add('d-none');
            if (priceInput) { priceInput.required = false; priceInput.value = '0'; }
            if (rentGroup) rentGroup.classList.add('d-none');
            if (durSelect) durSelect.required = false;
            if (giveawayNotice) giveawayNotice.classList.remove('d-none');
        } else if (type === 'RENT') {
            if (priceGroup) priceGroup.classList.remove('d-none');
            if (priceInput) { priceInput.required = true; if (priceInput.value === '0') priceInput.value = ''; }
            if (priceLabel) priceLabel.textContent = 'Rental Price (₹) *';
            if (rentGroup) rentGroup.classList.remove('d-none');
            if (durSelect) durSelect.required = true;
            if (giveawayNotice) giveawayNotice.classList.add('d-none');
        } else {
            if (priceGroup) priceGroup.classList.remove('d-none');
            if (priceInput) { priceInput.required = true; if (priceInput.value === '0') priceInput.value = ''; }
            if (priceLabel) priceLabel.textContent = 'Selling Price (₹) *';
            if (rentGroup) rentGroup.classList.add('d-none');
            if (durSelect) durSelect.required = false;
            if (giveawayNotice) giveawayNotice.classList.add('d-none');
        }
    }
    listingTypeInputs.forEach(function (el) { el.addEventListener('change', updateListingTypeFields); });
    updateListingTypeFields();

    const rentalDurationSelect = document.getElementById('rentalDurationType');
    const customDurationWrap = document.getElementById('customDurationWrap');
    if (rentalDurationSelect && customDurationWrap) {
        function toggleCustomDuration() {
            const isCustom = rentalDurationSelect.value === 'CUSTOM';
            customDurationWrap.classList.toggle('d-none', !isCustom);
            const inp = customDurationWrap.querySelector('input');
            if (inp) inp.required = isCustom;
        }
        rentalDurationSelect.addEventListener('change', toggleCustomDuration);
        toggleCustomDuration();
    }

    // 4. Product Image Gallery Switcher (Mouse + Keyboard Accessible)
    const mainImg = document.getElementById('galleryMainImg');
    document.querySelectorAll('.cr-gallery-thumb').forEach(function (thumb) {
        function activateThumb() {
            if (mainImg) {
                mainImg.src = thumb.src;
                if (thumb.alt) mainImg.alt = thumb.alt;
            }
            document.querySelectorAll('.cr-gallery-thumb').forEach(function (t) {
                t.classList.remove('active');
                t.setAttribute('aria-pressed', 'false');
            });
            thumb.classList.add('active');
            thumb.setAttribute('aria-pressed', 'true');
        }
        thumb.addEventListener('click', activateThumb);
        thumb.addEventListener('keydown', function (ev) {
            if (ev.key === 'Enter' || ev.key === ' ') {
                ev.preventDefault();
                activateThumb();
            }
        });
    });

    // 5. AJAX Save / Bookmark Listing Toggle
    document.querySelectorAll('.js-save-listing').forEach(function (btn) {
        btn.addEventListener('click', async function (e) {
            e.preventDefault();
            const listingId = btn.getAttribute('data-listing-id');
            if (!listingId) return;
            btn.disabled = true;
            try {
                const body = new URLSearchParams();
                body.append('listingId', listingId);
                const resp = await fetch(getContextPath() + '/api/saved/toggle', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                        'X-CSRF-Token': getCsrfToken(),
                        'X-Requested-With': 'XMLHttpRequest',
                        'Accept': 'application/json'
                    },
                    body: body.toString()
                });
                if (resp.status === 401) {
                    window.location.href = getContextPath() + '/login';
                    return;
                }
                const data = await resp.json();
                if (data.ok) {
                    btn.classList.toggle('saved', data.saved);
                    const icon = btn.querySelector('i');
                    const label = btn.querySelector('.save-label');
                    if (icon) icon.className = data.saved ? 'bi bi-bookmark-fill me-1' : 'bi bi-bookmark me-1';
                    if (label) label.textContent = data.saved ? 'Saved' : 'Save';
                }
            } catch (err) {
                console.error('Bookmark toggle failed', err);
            } finally {
                btn.disabled = false;
            }
        });
    });

    // 6. AJAX Messaging Form
    const ajaxMsgForm = document.getElementById('ajaxMessageForm');
    if (ajaxMsgForm) {
        const threadBox = document.getElementById('messageThreadBox');
        if (threadBox) threadBox.scrollTop = threadBox.scrollHeight;

        ajaxMsgForm.addEventListener('submit', async function (e) {
            e.preventDefault();
            const textarea = ajaxMsgForm.querySelector('textarea[name="body"]');
            const errBox = document.getElementById('msgErrorBox');
            const submitBtn = ajaxMsgForm.querySelector('button[type="submit"]');
            if (!textarea || !textarea.value.trim()) return;

            if (errBox) errBox.classList.add('d-none');
            submitBtn.disabled = true;

            try {
                const formData = new URLSearchParams(new FormData(ajaxMsgForm));
                const resp = await fetch(getContextPath() + '/messages/send', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                        'X-CSRF-Token': getCsrfToken(),
                        'X-Requested-With': 'XMLHttpRequest',
                        'Accept': 'application/json'
                    },
                    body: formData.toString()
                });
                const data = await resp.json();
                if (data.ok) {
                    const bubble = document.createElement('div');
                    bubble.className = 'cr-msg-bubble cr-msg-mine';
                    const bodyDiv = document.createElement('div');
                    bodyDiv.textContent = data.body;
                    const metaDiv = document.createElement('div');
                    metaDiv.className = 'small opacity-75 mt-1';
                    metaDiv.textContent = 'Just now';
                    bubble.appendChild(bodyDiv);
                    bubble.appendChild(metaDiv);
                    if (threadBox) {
                        const emptyNote = threadBox.querySelector('.js-empty-thread');
                        if (emptyNote) emptyNote.remove();
                        threadBox.appendChild(bubble);
                        threadBox.scrollTop = threadBox.scrollHeight;
                    }
                    textarea.value = '';
                } else if (errBox) {
                    errBox.textContent = data.error || 'Could not send message.';
                    errBox.classList.remove('d-none');
                }
            } catch (err) {
                if (errBox) {
                    errBox.textContent = 'Network error sending message. Please try again.';
                    errBox.classList.remove('d-none');
                }
            } finally {
                submitBtn.disabled = false;
            }
        });
    }

    // 7. AJAX Mark Notifications Read
    document.querySelectorAll('.js-mark-notif-read').forEach(function (btn) {
        btn.addEventListener('click', async function () {
            const id = btn.getAttribute('data-notif-id');
            const body = new URLSearchParams();
            if (id) body.append('notificationId', id);
            try {
                const resp = await fetch(getContextPath() + '/api/notifications/read', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                        'X-CSRF-Token': getCsrfToken(),
                        'X-Requested-With': 'XMLHttpRequest',
                        'Accept': 'application/json'
                    },
                    body: body.toString()
                });
                if (resp.ok) {
                    window.location.reload();
                }
            } catch (err) {
                console.error(err);
            }
        });
    });

    // 8. Admin Secure Student ID Document Preview Modal
    const idModal = document.getElementById('studentIdPreviewModal');
    if (idModal) {
        idModal.addEventListener('show.bs.modal', function (event) {
            const trigger = event.relatedTarget;
            if (!trigger) return;
            const docUrl = trigger.getAttribute('data-doc-url');
            const mime = trigger.getAttribute('data-doc-mime') || '';
            const studentName = trigger.getAttribute('data-student-name') || 'Student';
            const titleEl = idModal.querySelector('.modal-title');
            const bodyEl = idModal.querySelector('#idPreviewBody');
            if (titleEl) titleEl.textContent = 'Student ID Verification — ' + studentName;
            if (bodyEl) {
                bodyEl.innerHTML = '';
                if (mime.includes('pdf')) {
                    const iframe = document.createElement('iframe');
                    iframe.src = docUrl;
                    iframe.style.width = '100%';
                    iframe.style.height = '520px';
                    iframe.style.border = '1px solid #E4E1D6';
                    bodyEl.appendChild(iframe);
                } else {
                    const img = document.createElement('img');
                    img.src = docUrl;
                    img.alt = 'Submitted Student ID Card';
                    img.className = 'img-fluid rounded border';
                    bodyEl.appendChild(img);
                }
            }
        });
    }

    // 9. Dark-Pattern-Free Essential Cookie Notice Banner
    const cookieBanner = document.getElementById('crCookieBanner');
    if (cookieBanner) {
        try {
            if (!localStorage.getItem('cr_cookie_notice')) {
                cookieBanner.classList.remove('d-none');
            }
            const acceptBtn = document.getElementById('crCookieAcceptBtn');
            const dismissBtn = document.getElementById('crCookieDismissBtn');
            function acknowledge(choice) {
                localStorage.setItem('cr_cookie_notice', choice);
                cookieBanner.classList.add('d-none');
            }
            if (acceptBtn) acceptBtn.addEventListener('click', function () { acknowledge('essential_accepted'); });
            if (dismissBtn) dismissBtn.addEventListener('click', function () { acknowledge('essential_acknowledged'); });
        } catch (e) {
            // Storage disabled by browser privacy mode; leave hidden
        }
    }

    // 10. Live Product Photo Upload Preview on Create Listing page
    const productImgInput = document.getElementById('productImages');
    const previewContainer = document.getElementById('productImagePreview');
    if (productImgInput && previewContainer) {
        productImgInput.addEventListener('change', function () {
            previewContainer.innerHTML = '';
            const files = Array.from(productImgInput.files || []).slice(0, 4);
            files.forEach(function (file) {
                if (!file.type || !file.type.startsWith('image/')) return;
                const url = URL.createObjectURL(file);
                const img = document.createElement('img');
                img.src = url;
                img.alt = 'Selected product photo preview: ' + file.name;
                img.className = 'cr-gallery-thumb';
                img.onload = function () { URL.revokeObjectURL(url); };
                previewContainer.appendChild(img);
            });
        });
    }
})();

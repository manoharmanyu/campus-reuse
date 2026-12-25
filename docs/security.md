# Campus Reuse — Security Architecture & OWASP Review

This document details the security controls engineered into **Campus Reuse** and summarizes functional and security verification results.

---

## 1. Authentication & Session Security

| Control | Implementation |
| --- | --- |
| Password Hashing | BCrypt (`jBCrypt`, cost factor 12 with `SecureRandom` salts) in `PasswordUtil.java`. Plaintext passwords are never stored or logged. |
| Session Fixation Defense | `SessionUtil.establishLoginSession()` invalidates any pre-existing session and invokes `request.changeSessionId()` upon login. |
| Session Cookies | `HttpOnly=true`, `SameSite=Lax`, `tracking-mode=COOKIE` (no URL rewriting), 30-minute idle timeout (`WEB-INF/web.xml`). |
| Brute-Force Lockout | Per-account lockout (`failed_login_attempts >= 5` -> 15 min lock in `users.locked_until`) plus sliding-window per-IP rate limiting in `RateLimitFilter`. |
| Password Reset | Time-limited (30 min), single-use 256-bit `SecureRandom` tokens stored strictly as SHA-256 hashes in `password_reset_tokens` and consumed atomically via `SELECT ... FOR UPDATE`. |
| Logout | CSRF-protected `POST /logout` invalidating the server session completely. |

---

## 2. Authorization, RBAC & IDOR Defense

- **Server-Side RBAC:** `AdminFilter` validates `Role.ADMIN` directly against the live database on every `/admin/*` request; non-admins receive HTTP `403`. Users cannot self-register as administrators (`AuthService` hard-enforces `Role.STUDENT` and `AccountStatus.PENDING_VERIFICATION`).
- **Mandatory Student Verification Gate:** `VerifiedStudentFilter` and `ListingService.requireVerifiedStudent()` enforce `AccountStatus.VERIFIED` directly against the live database before allowing listing creation, editing, relisting, purchase requests, rental requests, or giveaway claims.
- **Immutable Verification Status:** `UserDAO.updatePermittedStudentFields()` updates only allowed student profile columns and never allows a student to alter `account_status` or `role`.
- **Ownership & Participant Isolation (Anti-IDOR):**
  - Editing, toggling status, deleting, or relisting verifies `listing.seller_id == currentUser.id`.
  - Responding to or completing transaction/rental requests verifies `request.owner_id == currentUser.id`.
  - Messaging queries strictly scope conversations to `(sender_id = me AND receiver_id = peer) OR (sender_id = peer AND receiver_id = me)`.
  - Reviews verify the reviewer was an actual participant in the `COMPLETED` transaction.

---

## 3. Injection, XSS & CSRF Protections

- **SQL Injection:** 100% of JDBC statements across all 16 DAOs use parameterized `PreparedStatement`. Dynamic `ORDER BY` clauses in `ListingDAO.search()` use a strict switch whitelist (`newest`, `price_asc`, `price_desc`).
- **XSS & Output Encoding:** All user-supplied data in JSP views is rendered with JSTL `<c:out value="..."/>`. AJAX DOM updates use `element.textContent` rather than `innerHTML`. `SecurityHeadersFilter` enforces a strict `Content-Security-Policy` blocking inline scripts (`script-src 'self' https://cdn.jsdelivr.net`, `object-src 'none'`).
- **CSRF Protection:** `CsrfFilter` enforces the Synchronizer Token Pattern on every `POST`, `PUT`, and `DELETE` request using constant-time byte comparison (`MessageDigest.isEqual`) against the session-bound token (`_csrf` parameter or `X-CSRF-Token` header for AJAX).

---

## 4. File Upload & Private Student ID Document Security

- **Magic-Byte Verification:** `FileUploadService.detectByMagicBytes()` inspects actual header signatures (`FF D8 FF` JPEG, `89 50 4E 47` PNG, `%PDF-` PDF) rather than trusting file extensions or client `Content-Type`.
- **Active Content Rejection:** Executable files (`MZ`), JSP webshells, and PDFs containing `/JavaScript`, `/JS`, or `/Launch` tokens are rejected.
- **Image Re-Encoding:** All product and profile photos are decoded with `ImageIO` and re-encoded onto a fresh RGB JPEG canvas (max 1600px), stripping EXIF metadata and polyglot payloads.
- **Private Storage Outside Web Root:** Student ID documents are stored under `storage.private.verifications.dir` outside `webapps/` with random UUID filenames (`sid_<uuid>.<ext>`), preventing direct URL access and path traversal.
- **Audit-Logged Admin Streaming & Retention Policy:** `SecureDocumentServlet` (`/admin/verification-doc`) is protected by `AdminFilter`, logs every view to `admin_audit_logs`, and supports both manual single-document deletion and automated retention-policy purging (`VerificationService.purgeExpiredVerificationDocuments()`).

---

## 5. Concurrency & Inventory Integrity

- All inventory transitions (`AVAILABLE -> RESERVED -> SOLD / GIVEN_AWAY`, `AVAILABLE -> RENTED -> AVAILABLE`) run inside JDBC transactions (`DatabaseConfig.inTransaction`) with pessimistic row locking (`SELECT ... FOR UPDATE`) and conditional `WHERE status = 'AVAILABLE'` updates.
- Two students cannot simultaneously reserve, purchase, rent, or claim the same item.
- `ReservationExpiryScheduler` releases expired reservations back to `AVAILABLE` automatically every 5 minutes (and on-demand before new requests).

---

## 6. Automated & Live Verification Matrix

All core functional and security tests are automated in `src/test/java/com/campusreuse/`:
- `CampusReuseServiceTest` (Registration, duplicate prevention, ID upload, admin approve/reject/resubmit/purge, unverified listing block, SELL/RENT/GIVEAWAY full lifecycles, concurrent reservation lock, SOLD lock & authorized relist, reservation timeout expiry, login lockout, single-use password reset token, message rate limiting, admin suspension).
- `CampusReuseSecurityTest` (Malicious JSP/EXE/JS-PDF upload rejection, path traversal prevention, clean JPEG re-encoding, XSS HTML escaping, SQL injection neutralization in search).
- Live integration verification against Apache Tomcat 10.1 + MariaDB/MySQL covering HTTP security headers, CSRF rejection (`403`), admin RBAC enforcement (`403`), private Student ID protection, and end-to-end UI flows.

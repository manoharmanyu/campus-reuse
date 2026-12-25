# Campus Reuse

> **Give It Another Life. Keep It Within Campus.**

**Campus Reuse** is a production-grade, student-exclusive university marketplace built with **Java 17, JSP, Java Servlets (Jakarta EE 10), JDBC, MySQL, Bootstrap 5, and Apache Tomcat 10.1**. It enables verified college students to **SELL**, **RENT**, and **GIVE AWAY** products they no longer need within their campus community.

---

## Key Capabilities

- **Mandatory Student ID Verification:** Students register with full academic details and upload an official college ID card (stored privately outside the public web root). Accounts start in `PENDING_VERIFICATION` and unlock marketplace publishing only after administrator approval.
- **Three Native Marketplace Workflows:**
  - **SELL:** Buy requests, 24-hour reservation locking, automatic `SOLD` transition on handover, and an authorized relisting workflow.
  - **RENT:** Daily, weekly, monthly, or custom durations, optional refundable security deposits, start/return date tracking, active rental locking (`RENTED`), and return confirmation back to `AVAILABLE`.
  - **GIVEAWAY:** Clearly labeled `FREE / GIVEAWAY` items with request-to-claim owner approval and automatic `GIVEN_AWAY` transition.
- **ACID Inventory Concurrency Control:** Database transactions with `SELECT ... FOR UPDATE` row locking and conditional updates prevent double-selling, double-reservations, and overlapping rentals. Expired reservations are automatically released by `ReservationExpiryScheduler`.
- **Full Discovery & Search:** Keyword search, 14 structured campus categories, Sell/Rent/Giveaway filter, min/max price, condition, college, campus, sorting (newest / lowest / highest price), and default `AVAILABLE`-only visibility with an opt-in archive toggle.
- **Privacy-First Communication & Profiles:** Student phone numbers and emails remain hidden unless explicitly enabled by the student. Built-in AJAX student-to-student messaging with participant isolation and anti-spam rate limiting.
- **Student & Administrator Dashboards:** Dedicated student dashboard (listings, requests, rentals, transactions, saved items, notifications, reviews) and RBAC-protected Admin Dashboard (ID verification viewer, retention purge, account suspension, listing moderation, report resolution, category management, security audit logs).
- **OWASP Security Hardening:** BCrypt (cost 12), session fixation protection, login lockout, single-use hashed password reset tokens, Synchronizer Token CSRF filter, strict CSP & security headers, PreparedStatement-only JDBC, magic-byte file upload verification, and ImageIO re-encoding.

---

## Project Architecture

```text
CampusReuse/
├── pom.xml
├── config.properties.example
├── database/
│   ├── schema.sql               # 16 normalized InnoDB tables with FKs & indexes
│   └── seed.sql                 # 14 categories + clearly labeled demo listings
├── docs/
│   ├── setup.md                 # Installation, MySQL & Tomcat deployment guide
│   └── security.md              # Complete OWASP security review & test matrix
└── src/
    ├── main/
    │   ├── java/com/campusreuse/
    │   │   ├── config/          # AppConfig (env/external props), DatabaseConfig (HikariCP)
    │   │   ├── model/           # Domain entities & marketplace status enums
    │   │   ├── dao/             # 16 PreparedStatement JDBC DAOs
    │   │   ├── service/         # Auth, Verification, Listing, Transaction, Message, Admin, FileUpload
    │   │   ├── filter/          # SecurityHeaders, RateLimit, Csrf, Auth, VerifiedStudent, Admin
    │   │   ├── controller/      # 20 Jakarta Servlets (MVC controllers & AJAX endpoints)
    │   │   └── util/            # PasswordUtil, CsrfUtil, ValidationUtil, SessionUtil, JsonUtil
    │   ├── resources/logback.xml
    │   └── webapp/
    │       ├── assets/          # Brand CSS (#123C2F / #F7F4E9 / #F2C94C), JS, product photography
    │       └── WEB-INF/
    │           ├── web.xml      # Security filter chain, session cookies, custom 403/404/500
    │           └── views/       # 24 responsive JSP pages + reusable fragments
    └── test/java/com/campusreuse/
        ├── CampusReuseServiceTest.java
        └── CampusReuseSecurityTest.java
```

---

## Quick Start

1. **Create database and load schema + seed data:**
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p campus_reuse < database/seed.sql
   ```
2. **Create your external config file** from `config.properties.example` and set `-Dcampusreuse.config=/path/to/config.properties` in Tomcat's `CATALINA_OPTS`.
3. **Run automated tests and build the WAR:**
   ```bash
   mvn clean package
   ```
4. **Deploy** `target/campus-reuse.war` to Apache Tomcat 10.1 (`webapps/`) and visit `http://localhost:8080/campus-reuse/`.

See [docs/setup.md](docs/setup.md) for full configuration instructions and [docs/security.md](docs/security.md) for the security audit.

---

## Seeded Demonstration Accounts

All demonstration records in `database/seed.sql` are clearly flagged (`is_demo = TRUE`) and visually badged as **Sample Listing** on the UI.

| Role | College Email | Password | Status |
| --- | --- | --- | --- |
| Administrator | `admin@campusreuse.edu` | `Admin@Campus2026` | `ADMIN` / `VERIFIED` |
| Verified Student | `ananya.sharma@nitcampus.edu` | `Student@2026` | `VERIFIED` |
| Verified Student | `rohan.verma@nitcampus.edu` | `Student@2026` | `VERIFIED` |
| Verified Student | `meera.nair@iitcampus.edu` | `Student@2026` | `VERIFIED` |
| Pending Student | `kabir.patel@nitcampus.edu` | `Student@2026` | `PENDING_VERIFICATION` |

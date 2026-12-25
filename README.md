# Campus Reuse

### Give It Another Life. Keep It Within Campus.

<p align="center">
  <strong>A Student-Exclusive Campus Marketplace</strong>
  <br/>
  Buy, Sell, Rent, and Give Away. All Within Your Campus Community.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/JSP-Jakarta%20EE%2010-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/MySQL-Database-4479A1?style=for-the-badge&logo=mysql&logoColor=white" />
  <img src="https://img.shields.io/badge/Bootstrap-5-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white" />
  <img src="https://img.shields.io/badge/Tomcat-10.1-F8DC75?style=for-the-badge&logo=apachetomcat&logoColor=black" />
</p>

<p align="center">
  <a href="https://github.com/manoharmanyu/campus-reuse">Repository</a> •
  <a href="https://github.com/manoharmanyu/campus-reuse/issues">Report an Issue</a> •
  <a href="https://github.com/manoharmanyu">Developer</a>
</p>

---

## Overview

**Campus Reuse** is a production-oriented, student-exclusive university marketplace designed to make campus communities more sustainable, affordable, and connected.

It provides a centralized platform where verified college students can sell unused belongings, rent essential products, or give away items they no longer need.

Unlike conventional online marketplaces, Campus Reuse is designed around a university environment, with mandatory student verification, controlled marketplace access, privacy-first communication, and transaction-aware inventory management.

The platform supports three independent marketplace workflows:

| Marketplace | Purpose |
|---|---|
| SELL | List products and complete student-to-student transactions. |
| RENT | Make products available for temporary use with rental periods and refundable deposits. |
| GIVE AWAY | Transfer usable products to other students free of charge. |

**Core philosophy:** Extend the life of useful products while reducing unnecessary spending and waste within campus communities.

---

## Key Features

### 1. Student Identity Verification

A student-exclusive marketplace requires a verified academic identity.

- Registration with complete academic information.
- College and university details.
- Secure college ID card upload.
- Private document storage outside the public web root.
- Administrator-controlled verification.
- Account states: `PENDING_VERIFICATION`, `VERIFIED`, `REJECTED`, and applicable account restrictions.
- Publishing permissions restricted to approved students.

### 2. Three Marketplace Workflows

**SELL | Student-to-Student Marketplace**

- Create product listings with descriptions, images, condition, and pricing.
- Allow interested students to submit purchase requests.
- Implement 24-hour reservation locking.
- Automatically transition completed handovers to `SOLD`.
- Provide an authorized relisting workflow.

**RENT | Campus Rental Marketplace**

- Daily, weekly, monthly, and custom rental durations.
- Optional refundable security deposits.
- Rental start and return date tracking.
- Active rental inventory locking.
- Automatic transition to `RENTED`.
- Return confirmation restores the listing to `AVAILABLE`.

**GIVE AWAY | Free Exchange**

- Publish products at zero cost.
- Clearly distinguish FREE / GIVEAWAY listings.
- Allow students to request items.
- Require owner approval before claiming.
- Automatically transition completed claims to `GIVEN_AWAY`.

### 3. Transaction-Safe Inventory Management

Inventory consistency is a fundamental part of Campus Reuse.

The application implements database-level transaction handling to prevent conflicting marketplace operations.

- ACID-compliant database transactions.
- `SELECT ... FOR UPDATE` row locking.
- Conditional inventory updates.
- Prevention of duplicate purchase reservations.
- Prevention of overlapping active rentals.
- Automated expiration of timed reservations.
- Scheduled cleanup through `ReservationExpiryScheduler`.

### 4. Advanced Marketplace Discovery

A structured discovery system makes it easier to find relevant products.

- Keyword-based product search.
- 14 structured campus categories.
- SELL / RENT / GIVEAWAY filters.
- Minimum and maximum price filters.
- Product condition filtering.
- College and campus filters.
- Sorting by newest, lowest price, and highest price.
- Available-only listings by default.
- Optional archived listing visibility.

### 5. Privacy-First Communication

Campus Reuse prioritizes student privacy.

- Student phone numbers remain hidden by default.
- Email visibility is controlled by the student.
- AJAX-based student-to-student messaging.
- Message participant authorization.
- Messaging rate limiting.
- Restricted access to conversations.
- Role-based access to sensitive profile information.

### 6. Student Dashboard

A centralized dashboard for managing marketplace activity.

- My listings.
- Purchase requests.
- Rental requests.
- Active rentals.
- Transactions.
- Saved items.
- Notifications.
- Student reviews.
- Profile and privacy settings.

### 7. Administrator Dashboard

A dedicated administrator interface with role-based access control.

- Student ID verification.
- Verification document viewer.
- Student account suspension.
- Listing moderation.
- Report management and resolution.
- Category management.
- Retention and document purge operations.
- Security audit logs.

---

## Technology Stack

| Layer | Technology |
|---|---|
| Programming Language | Java 17 |
| Presentation Layer | JSP |
| Backend | Java Servlets |
| Enterprise Platform | Jakarta EE 10 |
| Database | MySQL |
| Database Connectivity | JDBC |
| Connection Pooling | HikariCP |
| Frontend Framework | Bootstrap 5 |
| Frontend Technologies | HTML5, CSS3, JavaScript |
| Web Server | Apache Tomcat 10.1 |
| Build Automation | Apache Maven |
| Password Hashing | BCrypt |
| Logging | Logback |
| Testing | JUnit |

---

## System Architecture

Campus Reuse follows a layered MVC-based architecture that separates presentation, request handling, business logic, database operations, and security enforcement.

```text
                 CAMPUS REUSE
                      |
          +-----------+-----------+
          |                       |
      JSP / UI              Static Assets
          |                 CSS / JS / Images
          |
    Jakarta Servlets
          |
    Security Filters
          |
    Service Layer
          |
    +-----+------------------+
    |                        |
  JDBC DAOs             Business Logic
    |                        |
    +-----------+------------+
                |
           MySQL Database
                |
       Transaction Management
```

### Directory Structure

```text
CampusReuse/
│
├── pom.xml
├── config.properties.example
│
├── database/
│   ├── schema.sql
│   └── seed.sql
│
├── docs/
│   ├── setup.md
│   └── security.md
│
└── src/
    ├── main/
    │   ├── java/com/campusreuse/
    │   │   ├── config/
    │   │   ├── model/
    │   │   ├── dao/
    │   │   ├── service/
    │   │   ├── filter/
    │   │   ├── controller/
    │   │   └── util/
    │   │
    │   ├── resources/
    │   │   └── logback.xml
    │   │
    │   └── webapp/
    │       ├── assets/
    │       └── WEB-INF/
    │           ├── web.xml
    │           └── views/
    │
    └── test/
        └── java/com/campusreuse/
            ├── CampusReuseServiceTest.java
            └── CampusReuseSecurityTest.java
```

### Architecture Components

| Component | Responsibility |
|---|---|
| Config | Environment configuration and database connection management. |
| Model | Domain entities and marketplace status definitions. |
| DAO | Database operations through PreparedStatement-based JDBC. |
| Service | Authentication, verification, listings, transactions, messaging, and administration. |
| Filter | Authentication, authorization, CSRF, rate limiting, and security headers. |
| Controller | Jakarta Servlet request handling and AJAX endpoints. |
| Utility | Password handling, validation, session management, CSRF, and JSON utilities. |
| Views | JSP-based responsive user interfaces. |

---

## Database Design

The database uses **16 normalized InnoDB tables** with foreign-key relationships and indexes.

The database schema is maintained in:

```text
database/schema.sql
```

Demo records and initial category data are maintained in:

```text
database/seed.sql
```

The database design supports:

- Student accounts and academic identities.
- Student verification.
- Product listings.
- Marketplace categories.
- Purchase requests.
- Reservation locking.
- Rental records.
- Rental return confirmation.
- Giveaway claims.
- Student messaging.
- Notifications.
- Saved products.
- Reviews.
- Reports and moderation.
- Administrator operations.
- Security auditing.

All inventory-sensitive operations use transaction-aware database operations to maintain consistency.

---

## Security Architecture

Security is treated as a core system requirement rather than an optional feature.

Campus Reuse incorporates security controls aligned with OWASP application security practices.

| Security Control | Implementation |
|---|---|
| Password Security | BCrypt with cost factor 12 |
| SQL Injection Protection | PreparedStatement-only JDBC |
| CSRF Protection | Synchronizer Token Pattern |
| Session Security | Session fixation protection |
| Authentication | Authentication filters |
| Authorization | Role-based access control |
| Login Abuse Prevention | Login lockout and rate limiting |
| Password Recovery | Single-use hashed reset tokens |
| Security Headers | CSP and additional HTTP security headers |
| File Upload Validation | Magic-byte verification |
| Image Processing | ImageIO re-encoding |
| Sensitive Documents | Private storage outside public web root |
| Messaging Abuse | Rate limiting and participant isolation |
| Inventory Integrity | Database transactions and row locking |

Additional security implementation details and test scenarios are documented in:

```text
docs/security.md
```

---

## Installation & Setup

### Prerequisites

Install the following software before running the application:

- JDK 17
- Apache Maven
- MySQL Server
- Apache Tomcat 10.1

Verify your Java and Maven installations:

```bash
java -version
mvn -version
```

### 1. Clone the Repository

```bash
git clone https://github.com/manoharmanyu/campus-reuse.git
```

```bash
cd campus-reuse
```

### 2. Create the MySQL Database

Load the database schema:

```bash
mysql -u root -p < database/schema.sql
```

Load initial categories and demonstration data:

```bash
mysql -u root -p campus_reuse < database/seed.sql
```

### 3. Configure the Application

Create an external configuration file based on:

```text
config.properties.example
```

Configure the database credentials and required application settings.

Set the configuration file location through the Tomcat environment:

```bash
-Dcampusreuse.config=/path/to/config.properties
```

The configuration must remain outside the publicly accessible web application directory.

Do not commit actual credentials, private student IDs, or production secrets to GitHub.

### 4. Build the Application

Run:

```bash
mvn clean package
```

This builds the deployable WAR file:

```text
target/campus-reuse.war
```

### 5. Deploy on Apache Tomcat

Copy the generated WAR file into the Tomcat deployment directory:

```text
apache-tomcat-10.1/webapps/
```

Start Apache Tomcat:

**Windows**

```bash
catalina.bat run
```

**Linux / macOS**

```bash
./catalina.sh run
```

Open the application:

```text
http://localhost:8080/campus-reuse/
```

For complete deployment and configuration information, refer to:

- `docs/setup.md`
- `docs/security.md`

---

## Demonstration Accounts

The seed database contains demonstration accounts for testing the marketplace workflows.

All seeded demonstration records are flagged with:

```sql
is_demo = TRUE
```

| Role | Email | Password | Account Status |
|---|---|---|---|
| Administrator | `admin@campusreuse.edu` | `Admin@Campus2026` | ADMIN / VERIFIED |
| Verified Student | `ananya.sharma@nitcampus.edu` | `Student@2026` | VERIFIED |
| Verified Student | `rohan.verma@nitcampus.edu` | `Student@2026` | VERIFIED |
| Verified Student | `meera.nair@iitcampus.edu` | `Student@2026` | VERIFIED |
| Pending Student | `kabir.patel@nitcampus.edu` | `Student@2026` | PENDING_VERIFICATION |

**Important:** These are demonstration credentials, not production credentials. Do not deploy seeded accounts or their passwords to a publicly accessible production environment. Change or disable them before production deployment.

Demonstration listings are visually labeled as **Sample Listing**.

---

## UI Branding

Campus Reuse uses a minimal, campus-oriented visual identity.

| Color | Hex Code | Purpose |
|---|---|---|
| Dark Green | `#123C2F` | Primary brand color |
| Ivory | `#F7F4E9` | Background and surfaces |
| Yellow | `#F2C94C` | Highlights and accents |

The interface is designed around clarity, usability, and a consistent student marketplace experience.

---

## Testing

The project includes automated service and security test classes:

```text
src/test/java/com/campusreuse/
```

Available test classes:

```text
CampusReuseServiceTest.java
CampusReuseSecurityTest.java
```

Run the test suite:

```bash
mvn test
```

Build the complete application:

```bash
mvn clean package
```

---

## Project Documentation

| Document | Description |
|---|---|
| `docs/setup.md` | Environment configuration, database setup, and Tomcat deployment. |
| `docs/security.md` | Application security review and security test matrix. |
| `database/schema.sql` | Database schema, relationships, and indexes. |
| `database/seed.sql` | Marketplace categories and demo records. |

---

## Future Enhancements

Potential development directions include:

- Integrated payment processing.
- College-specific email domain verification.
- Automated student verification integrations.
- Improved marketplace recommendation systems.
- Advanced transaction analytics.
- Additional campus-level marketplace management.
- Enhanced mobile-responsive experiences.

These are planned development directions, not claims of currently implemented functionality.

---

## Contributing

Contributions, bug reports, and feature suggestions are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Implement and test your changes.
4. Commit with a meaningful message.
5. Open a pull request with a clear description.

For bugs and suggestions, use the [GitHub Issues](https://github.com/manoharmanyu/campus-reuse/issues) section.

---

## Project Information

| Attribute | Details |
|---|---|
| Project | Campus Reuse |
| Category | University Marketplace |
| Architecture | MVC / Layered Architecture |
| Backend | Java 17 / Jakarta EE 10 |
| Database | MySQL |
| Deployment | Apache Tomcat 10.1 |
| Repository | [manoharmanyu/campus-reuse](https://github.com/manoharmanyu/campus-reuse) |
| License | Refer to the repository license file. |

---

<p align="center">
  <strong>Campus Reuse</strong>
  <br/>
  Give It Another Life. Keep It Within Campus.
  <br/><br/>
  Built to make student communities more sustainable.
</p>

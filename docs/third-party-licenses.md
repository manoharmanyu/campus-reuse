# Campus Reuse — Third-Party SDKs, Fonts & Asset Licensing Inventory

Campus Reuse intentionally minimizes third-party dependencies and loads **zero advertising, analytics, or behavioral tracking SDKs**.

## 1. Frontend Libraries & Web Fonts

| Asset / SDK | Source / CDN | Integrity / Pinning | License |
| --- | --- | --- | --- |
| Bootstrap 5.3.3 (CSS & JS) | `cdn.jsdelivr.net` | Pinned `5.3.3` + Subresource Integrity (`sha384`) | MIT License |
| Bootstrap Icons 1.11.3 | `cdn.jsdelivr.net` | Pinned `1.11.3` + Subresource Integrity (`sha384`) | MIT License |
| Inter Web Font | `fonts.googleapis.com` | Open-source font | SIL Open Font License (OFL) 1.1 |
| DM Sans Web Font | `fonts.googleapis.com` | Open-source font | SIL Open Font License (OFL) 1.1 |

## 2. Product & Hero Demonstration Images
- All demonstration images in `src/main/webapp/assets/images/demo/` (`hero-campus.jpg`, `demo-laptop.jpg`, `demo-textbooks.jpg`, `demo-bicycle.jpg`) were generated specifically for Campus Reuse demonstration records and carry no third-party stock copyright restrictions.
- All demonstration records are explicitly marked `is_demo = TRUE` in the database and visually labeled **Sample Listing** on the UI.

## 3. Java Backend Dependencies (`pom.xml`)

| Library | Version | Purpose | License |
| --- | --- | --- | --- |
| Jakarta Servlet API (`jakarta.servlet-api`) | 6.0.0 | Servlet container contract (provided by Tomcat 10.1) | EPL 2.0 / GPL-2.0-with-classpath-exception |
| Jakarta JSP API & JSTL (`org.glassfish.web:jakarta.servlet.jsp.jstl`) | 3.0.1 | Presentation layer & `<c:out>` XSS escaping | EPL 2.0 |
| MySQL Connector/J (`com.mysql:mysql-connector-j`) | 8.4.0 | MySQL/MariaDB JDBC driver | GPLv2 with Universal FOSS Exception |
| HikariCP (`com.zaxxer:HikariCP`) | 5.1.0 | JDBC connection pooling & pool telemetry | Apache License 2.0 |
| jBCrypt (`org.mindrot:jbcrypt`) | 0.4 | BCrypt (cost 12) password hashing | ISC / BSD License |
| Gson (`com.google.code.gson:gson`) | 2.11.0 | JSON serialization for AJAX & `/health` | Apache License 2.0 |
| SLF4J API (`org.slf4j:slf4j-api`) | 2.0.16 | Structured logging facade | MIT License |
| Logback Classic (`ch.qos.logback:logback-classic`) | 1.5.12 | Rolling structured log output | EPL 1.0 / LGPL 2.1 |
| JUnit Jupiter & H2 (test scope only) | 5.11.3 / 2.3.232 | Automated functional & security tests | EPL 2.0 / MPL 2.0 |

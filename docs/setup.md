# Campus Reuse — Installation, Configuration & Deployment Guide

## Prerequisites

- **Java Development Kit (JDK):** Java 17 or later
- **Apache Maven:** 3.9+
- **MySQL Server:** MySQL 8.0+ (or MariaDB 10.11+ / 11.4+ MySQL-compatible server)
- **Servlet Container:** Apache Tomcat 10.1+ (Jakarta EE 10 / Servlet 6.0 / JSP 3.1)

---

## 1. Database Setup (MySQL)

1. Start your MySQL service.
2. Create a dedicated least-privilege application user (recommended over `root`):

```sql
CREATE DATABASE IF NOT EXISTS campus_reuse
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER 'campus_reuse_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_STRONG_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON campus_reuse.* TO 'campus_reuse_app'@'localhost';
FLUSH PRIVILEGES;
```

3. Load the normalized relational schema (16 tables) and initial seed data (14 categories + clearly labeled sample demo listings):

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p campus_reuse < database/seed.sql
```

---

## 2. Externalized Configuration (Zero Hardcoded Secrets)

Database credentials and storage paths are **never hardcoded** in source code. Configure them either via environment variables OR an external properties file outside the repository.

### Option A: External Properties File (Recommended)

Copy `config.properties.example` to a secure path outside your repository (for example `/etc/campus-reuse/config.properties` or `C:\campus-reuse-config\config.properties`):

```properties
db.url=jdbc:mysql://localhost:3306/campus_reuse?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
db.username=campus_reuse_app
db.password=REPLACE_WITH_STRONG_PASSWORD
db.pool.max=20
db.pool.min=4

# Private verification documents MUST reside outside Tomcat webapps/
storage.public.uploads.dir=C:/campus-reuse-data/public-uploads
storage.private.verifications.dir=C:/campus-reuse-data/private-verifications

security.reservation.timeout.hours=24
security.id.retention.days=90
security.login.max.attempts=5
security.login.lockout.minutes=15
security.cookie.secure=false
app.base.url=http://localhost:8080/campus-reuse
```

Point Tomcat to this file in `CATALINA_OPTS` (or `setenv.sh` / `setenv.bat`):

```bash
# Linux/macOS (CATALINA_HOME/bin/setenv.sh)
export CATALINA_OPTS="$CATALINA_OPTS -Dcampusreuse.config=/etc/campus-reuse/config.properties"

# Windows (CATALINA_HOME\bin\setenv.bat)
set "CATALINA_OPTS=%CATALINA_OPTS% -Dcampusreuse.config=C:\campus-reuse-config\config.properties"
```

### Option B: Environment Variables

- `CAMPUS_REUSE_DB_URL`
- `CAMPUS_REUSE_DB_USER`
- `CAMPUS_REUSE_DB_PASSWORD`
- `CAMPUS_REUSE_PUBLIC_UPLOADS_DIR`
- `CAMPUS_REUSE_PRIVATE_VERIFICATIONS_DIR`

---

## 3. Build & Test the WAR

```bash
mvn clean package
```

This runs all JUnit 5 functional & security tests and produces:
`target/campus-reuse.war`

---

## 4. Deploy to Apache Tomcat 10.1

1. Copy `target/campus-reuse.war` into `<TOMCAT_HOME>/webapps/campus-reuse.war`.
2. Start Tomcat:
   - Windows: `<TOMCAT_HOME>\bin\startup.bat`
   - Linux/macOS: `<TOMCAT_HOME>/bin/startup.sh`
3. Open `http://localhost:8080/campus-reuse/` in your browser.

---

## 5. Production HTTPS Checklist

Before exposing Campus Reuse to a campus network:
1. Terminate TLS 1.2/1.3 via Nginx/Apache reverse proxy or a Tomcat HTTPS `<Connector>`.
2. Set `<secure>true</secure>` inside `WEB-INF/web.xml` `<session-config><cookie-config>` and set `security.cookie.secure=true`.
3. Enable MySQL TLS (`useSSL=true&requireSSL=true`).
4. Replace all demo seed accounts or run `DELETE FROM users WHERE is_demo = TRUE` after creating your production administrator account.
5. Run `mvn dependency-check:check` periodically to verify third-party JARs against NVD advisories.

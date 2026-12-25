# Campus Reuse — Production Operations, Monitoring, Backup & Rollback Runbook

## 1. Database Migrations Strategy
All schema changes live as immutable, ordered SQL scripts under `database/migrations/` and are recorded in `schema_migrations`:
- `V1__initial_schema.sql`: 16-table normalized baseline.
- `V2__compliance_privacy_and_deletion.sql`: Data minimization (`personal_email` nullable), `age_consent_confirmed`, email opt-in/unsubscribe tokens, `data_deletion_requests`, and removal of synthetic reviews.

**Rule (Expand-and-Contract):** Never drop or rename columns in the same release as application code removal so rollbacks remain zero-downtime compatible.

---

## 2. CI/CD Deployment Pipeline
Configured in `.github/workflows/ci-cd.yml`:
1. Verifies zero tracked `.env`, `config.properties`, or key files.
2. Compiles Java 17 and runs the full JUnit 5 functional & security test suite (`mvn -B clean verify`).
3. Runs OWASP Dependency-Check (`org.owasp:dependency-check-maven`) failing on CVSS >= 7.
4. Archives versioned `campus-reuse.war` artifacts (`campus-reuse-war-<sha>`) for 30 days.
5. Gates deployment on post-deploy `/health` returning `{"status":"UP"}`.

---

## 3. Application Monitoring & Structured Request Logging
- **Health Endpoint:** `GET /health` returns HTTP `200` (`status: UP`) or `503` (`status: DEGRADED`) with live DB query latency (`SELECT 1`), HikariCP active/idle connection counts, JVM heap usage, and uptime — with zero credentials or PII exposed.
- **Request Logging:** `RequestLoggingFilter` attaches a unique `X-Request-Id` response header and SLF4J MDC correlation ID, logging `method`, `path`, `status`, `durationMs`, `userId`, and client IP to rolling daily logs (`logs/campus-reuse.YYYY-MM-DD.log`, 30-day retention). Passwords, tokens, and bodies are never logged.

---

## 4. Backup & Disaster Recovery (RPO / RTO)
- **Automated Daily Backups:** Run `scripts/backup-db.sh` (Linux) or `scripts/backup-db.ps1` (Windows) via cron/Task Scheduler using `mysqldump --single-transaction --routines --triggers` + SHA-256 checksums + 14-day retention pruning.
- **Off-Host Upload Storage:** Sync `storage.public.uploads.dir` and encrypted `storage.private.verifications.dir` daily to off-host object storage.
- **Targets:** RPO <= 24 hours (daily dump, or <= 5 min with MySQL binlog PITR); RTO <= 30 minutes.
- **Quarterly Recovery Drill:** Test restoring the latest `.sql.gz` dump into an isolated staging schema and verify `SHOW TABLES` + `/health`.

---

## 5. Rollback Strategy
Every release archives the prior working WAR before overwriting `webapps/campus-reuse.war`. If post-deploy checks or error rates fail:
1. Run `./scripts/restore-and-rollback.sh /var/releases/campus-reuse-<prev-sha>.war` (optionally passing the pre-deploy DB snapshot if a destructive migration occurred).
2. The script stops Tomcat cleanly, restores the previous WAR, restarts Tomcat, and verifies `GET /health` returns `{"status":"UP"}`.

---

## 6. Performance Benchmarking
Run `.\scripts\perf-test.ps1 -TotalRequests 60 -Concurrency 6` against staging/local Tomcat to measure throughput, `p50`/`p95`/`p99` latencies, and verify zero HTTP 5xx errors under concurrent load.

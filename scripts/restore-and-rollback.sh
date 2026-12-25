#!/usr/bin/env bash
# Campus Reuse — Safe Release Rollback & Health Verification Script
# Usage: ./scripts/restore-and-rollback.sh /var/releases/campus-reuse-PREVIOUS.war [/var/backups/campus-reuse/dump.sql.gz]
set -euo pipefail

TOMCAT_HOME="${TOMCAT_HOME:-/opt/tomcat}"
APP_URL="${APP_URL:-http://127.0.0.1:8080/campus-reuse}"
PREVIOUS_WAR="${1:?Usage: $0 <previous-war-path> [optional-db-backup.sql.gz]}"
DB_BACKUP="${2:-}"

if [[ ! -f "$PREVIOUS_WAR" ]]; then
  echo "ERROR: Rollback WAR not found at $PREVIOUS_WAR"
  exit 1
fi

echo "[1/4] Stopping Tomcat cleanly..."
"$TOMCAT_HOME/bin/shutdown.sh" || true
sleep 4

if [[ -n "$DB_BACKUP" ]]; then
  echo "[2/4] Restoring database backup $DB_BACKUP..."
  gunzip -c "$DB_BACKUP" | mysql --host="${DB_HOST:-127.0.0.1}" --port="${DB_PORT:-3306}" --user="${DB_USER:-root}"
else
  echo "[2/4] Skipping DB restore (expand-and-contract forward-compatible schema)."
fi

echo "[3/4] Restoring previous WAR ($PREVIOUS_WAR)..."
rm -rf "$TOMCAT_HOME/webapps/campus-reuse" "$TOMCAT_HOME/webapps/campus-reuse.war"
cp "$PREVIOUS_WAR" "$TOMCAT_HOME/webapps/campus-reuse.war"
"$TOMCAT_HOME/bin/startup.sh"

echo "[4/4] Verifying /health endpoint..."
for i in $(seq 1 20); do
  if curl -fsS "${APP_URL}/health" | grep -q '"status":"UP"'; then
    echo "ROLLBACK SUCCESSFUL: ${APP_URL}/health returned UP."
    exit 0
  fi
  sleep 2
done

echo "ERROR: Application failed health check after rollback!"
exit 1

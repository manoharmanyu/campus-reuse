#!/usr/bin/env bash
# Campus Reuse — Production MySQL Backup Script (Linux/macOS)
# Set MYSQL_PWD in environment or ~/.my.cnf (never hardcode passwords in script)
set -euo pipefail

DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"
DB_USER="${DB_USER:-root}"
DB_NAME="${DB_NAME:-campus_reuse}"
BACKUP_DIR="${BACKUP_DIR:-/var/backups/campus-reuse}"
RETENTION_DAYS="${RETENTION_DAYS:-14}"

mkdir -p "$BACKUP_DIR"
STAMP="$(date -u +%Y%m%d_%H%M%S)"
OUT_FILE="${BACKUP_DIR}/${DB_NAME}_${STAMP}.sql.gz"

echo "[$(date -Is)] Starting consistent dump of ${DB_NAME}..."
mysqldump --host="$DB_HOST" --port="$DB_PORT" --user="$DB_USER" \
  --single-transaction --routines --triggers --hex-blob \
  --databases "$DB_NAME" | gzip -9 > "$OUT_FILE"

sha256sum "$OUT_FILE" > "${OUT_FILE}.sha256"
echo "[$(date -Is)] Backup complete: $OUT_FILE"

find "$BACKUP_DIR" -name "${DB_NAME}_*.sql.gz*" -mtime +"$RETENTION_DAYS" -delete
echo "[$(date -Is)] Pruned backups older than ${RETENTION_DAYS} days."

# Campus Reuse — Automated MySQL Backup Script (Windows PowerShell)
# Usage: .\scripts\backup-db.ps1 -DbHost 127.0.0.1 -DbPort 3307 -DbUser root -BackupDir "E:\backups\campus-reuse"
param(
    [string]$DbHost = "127.0.0.1",
    [int]$DbPort = 3306,
    [string]$DbUser = "root",
    [string]$DbName = "campus_reuse",
    [string]$BackupDir = ".\backups",
    [int]$RetentionDays = 14,
    [string]$DumpExe = "mysqldump"
)

$ErrorActionPreference = "Stop"
New-Item -ItemType Directory -Force -Path $BackupDir | Out-Null

$stamp = Get-Date -Format "yyyyMMdd_HHmmss"
$sqlFile = Join-Path $BackupDir "${DbName}_${stamp}.sql"
$zipFile = "${sqlFile}.zip"

Write-Host "Creating consistent transactional dump of $DbName..."
& $DumpExe --host=$DbHost --port=$DbPort --user=$DbUser --single-transaction --routines --triggers --databases $DbName > $sqlFile
if ($LASTEXITCODE -ne 0) { throw "Database dump failed with exit code $LASTEXITCODE" }

Compress-Archive -Path $sqlFile -DestinationPath $zipFile -Force
Remove-Item $sqlFile -Force
Write-Host "Backup archived: $zipFile"

# Prune backups older than RetentionDays
$cutoff = (Get-Date).AddDays(-$RetentionDays)
Get-ChildItem -Path $BackupDir -Filter "${DbName}_*.zip" | Where-Object { $_.LastWriteTime -lt $cutoff } | Remove-Item -Force
Write-Host "Retention cleanup complete (kept last $RetentionDays days)."

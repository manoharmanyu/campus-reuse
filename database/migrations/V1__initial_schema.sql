-- ============================================================================
-- Migration V1: Initial Campus Reuse Schema (Baseline)
-- Managed via database/migrations/ and tracked in schema_migrations
-- ============================================================================
-- Baseline matches database/schema.sql (16 core relational tables).
-- For fresh installs, run database/schema.sql followed by V2+ migrations.

CREATE TABLE IF NOT EXISTS schema_migrations (
    version VARCHAR(32) PRIMARY KEY,
    description VARCHAR(200) NOT NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO schema_migrations (version, description)
VALUES ('V1', 'Initial normalized 16-table Campus Reuse schema');

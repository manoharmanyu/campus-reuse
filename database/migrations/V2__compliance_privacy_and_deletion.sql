-- ============================================================================
-- Migration V2: Privacy Compliance, Age Consent, Email Unsubscribe & Data Deletion
-- ============================================================================

USE campus_reuse;

CREATE TABLE IF NOT EXISTS schema_migrations (
    version VARCHAR(32) PRIMARY KEY,
    description VARCHAR(200) NOT NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1. Make personal_email optional (data minimization: don't force unnecessary secondary email)
ALTER TABLE users
    MODIFY COLUMN personal_email VARCHAR(160) NULL DEFAULT NULL,
    ADD COLUMN IF NOT EXISTS age_consent_confirmed BOOLEAN NOT NULL DEFAULT TRUE AFTER is_demo;

-- 2. Email notification opt-in (opt-in by default = FALSE to avoid dark patterns) & one-click unsubscribe token
ALTER TABLE user_profiles
    ADD COLUMN IF NOT EXISTS email_notifications_opt_in BOOLEAN NOT NULL DEFAULT FALSE AFTER preferred_contact_method,
    ADD COLUMN IF NOT EXISTS email_unsubscribe_token VARCHAR(64) NULL DEFAULT NULL AFTER email_notifications_opt_in;

-- Ensure existing profiles have a unique unsubscribe token
UPDATE user_profiles
SET email_unsubscribe_token = SHA2(CONCAT(user_id, '-', RAND(), '-', NOW()), 256)
WHERE email_unsubscribe_token IS NULL;

-- 3. Formal Data Deletion Requests table (GDPR / DPDP right to erasure)
CREATE TABLE IF NOT EXISTS data_deletion_requests (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    reason VARCHAR(500) NULL,
    status ENUM('PENDING', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    processed_by_admin_id BIGINT UNSIGNED NULL DEFAULT NULL,
    admin_notes VARCHAR(500) NULL DEFAULT NULL,
    requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP NULL DEFAULT NULL,
    CONSTRAINT fk_ddr_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ddr_admin FOREIGN KEY (processed_by_admin_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_ddr_status (status, requested_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Remove synthetic seeded review if present (zero fake reviews policy)
DELETE FROM reviews WHERE id = 1 AND transaction_id = 1 AND comment LIKE 'Super punctual at the library handover%';

INSERT IGNORE INTO schema_migrations (version, description)
VALUES ('V2', 'Data minimization, age consent, email unsubscribe, and data deletion requests');

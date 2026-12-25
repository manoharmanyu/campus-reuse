-- ============================================================================
-- Migration V3: Admin Username Login, Google OAuth 2.0, Rich Product Details,
--               and Clean Marketplace (Uploaded Products Only)
-- ============================================================================

USE campus_reuse;

-- 1. Add username (for Admin/user login by email or username) and google_id (Google OAuth 2.0)
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS username VARCHAR(80) NULL DEFAULT NULL AFTER full_name,
    ADD COLUMN IF NOT EXISTS google_id VARCHAR(128) NULL DEFAULT NULL AFTER password_hash;

-- Add unique indexes safely if not present
CREATE UNIQUE INDEX IF NOT EXISTS uq_users_username ON users (username);
CREATE UNIQUE INDEX IF NOT EXISTS uq_users_google_id ON users (google_id);

-- 2. Add rich product detail fields collected during item upload
ALTER TABLE listings
    ADD COLUMN IF NOT EXISTS brand_model VARCHAR(120) NULL DEFAULT NULL AFTER title,
    ADD COLUMN IF NOT EXISTS item_age_usage VARCHAR(120) NULL DEFAULT NULL AFTER product_condition;

-- 3. Provision Administrator Account: kodurupavithra06@gmail.com / Adminpavitra (BCrypt cost 12)
INSERT INTO users (
    full_name, username, college_email, personal_email, mobile_number,
    college_name, department, course_degree, academic_year, student_roll_number,
    password_hash, role, account_status, is_demo, age_consent_confirmed
) VALUES (
    'Pavitra Koduru (Admin)', 'Adminpavitra', 'kodurupavithra06@gmail.com', NULL, '+91 90000 00002',
    'Campus Reuse Central Administration', 'Administration', 'Staff', 'Admin', 'ADMIN-PAVITRA',
    '$2a$12$udx21z.P1HKmJCbX.jMqV.wFdQqhBm1yWS/SqPF7hCexU3mPq0p2C',
    'ADMIN', 'VERIFIED', FALSE, TRUE
) ON DUPLICATE KEY UPDATE
    username = 'Adminpavitra',
    password_hash = '$2a$12$udx21z.P1HKmJCbX.jMqV.wFdQqhBm1yWS/SqPF7hCexU3mPq0p2C',
    role = 'ADMIN',
    account_status = 'VERIFIED',
    failed_login_attempts = 0,
    locked_until = NULL;

INSERT IGNORE INTO user_profiles (user_id, bio, campus_location, show_phone_to_verified, show_email_to_verified, preferred_contact_method, email_notifications_opt_in, email_unsubscribe_token)
SELECT id, 'Campus Reuse Platform Administrator', 'Admin Office', FALSE, FALSE, 'IN_APP', FALSE, SHA2(CONCAT(id, '-admin-unsub'), 256)
FROM users WHERE college_email = 'kodurupavithra06@gmail.com';

-- 4. Remove pre-seeded demonstration listings so buy/rent/claim provisions appear ONLY for real uploaded products
DELETE FROM reviews WHERE listing_id IN (SELECT id FROM listings WHERE is_demo = TRUE);
DELETE FROM transactions WHERE listing_id IN (SELECT id FROM listings WHERE is_demo = TRUE);
DELETE FROM transaction_requests WHERE listing_id IN (SELECT id FROM listings WHERE is_demo = TRUE);
DELETE FROM rental_requests WHERE listing_id IN (SELECT id FROM listings WHERE is_demo = TRUE);
DELETE FROM saved_listings WHERE listing_id IN (SELECT id FROM listings WHERE is_demo = TRUE);
DELETE FROM listings WHERE is_demo = TRUE;

INSERT IGNORE INTO schema_migrations (version, description)
VALUES ('V3', 'Admin username login, Google OAuth 2.0, rich product details, uploaded-only marketplace');

-- ============================================================================
-- CAMPUS REUSE - Production MySQL Relational Database Schema (3NF)
-- Engine: InnoDB | Charset: utf8mb4_unicode_ci
-- ============================================================================

CREATE DATABASE IF NOT EXISTS campus_reuse
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campus_reuse;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS password_reset_tokens;
DROP TABLE IF EXISTS admin_audit_logs;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS reports;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS saved_listings;
DROP TABLE IF EXISTS messages;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS transaction_requests;
DROP TABLE IF EXISTS rental_requests;
DROP TABLE IF EXISTS listing_images;
DROP TABLE IF EXISTS listings;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS user_profiles;
DROP TABLE IF EXISTS student_verifications;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. USERS
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    username VARCHAR(80) NULL DEFAULT NULL,
    college_email VARCHAR(160) NOT NULL,
    personal_email VARCHAR(160) NULL DEFAULT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    college_name VARCHAR(160) NOT NULL,
    department VARCHAR(120) NOT NULL,
    course_degree VARCHAR(120) NOT NULL,
    academic_year VARCHAR(40) NOT NULL,
    student_roll_number VARCHAR(60) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    google_id VARCHAR(128) NULL DEFAULT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    account_status ENUM('PENDING_VERIFICATION', 'VERIFIED', 'REJECTED', 'SUSPENDED') NOT NULL DEFAULT 'PENDING_VERIFICATION',
    failed_login_attempts INT UNSIGNED NOT NULL DEFAULT 0,
    locked_until TIMESTAMP NULL DEFAULT NULL,
    is_demo BOOLEAN NOT NULL DEFAULT FALSE,
    age_consent_confirmed BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_college_email UNIQUE (college_email),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_google_id UNIQUE (google_id),
    CONSTRAINT uq_users_college_roll UNIQUE (college_name, student_roll_number),
    INDEX idx_users_status (account_status),
    INDEX idx_users_role (role),
    INDEX idx_users_college (college_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. STUDENT VERIFICATIONS (Private ID Documents Stored Outside Public Webroot)
-- ----------------------------------------------------------------------------
CREATE TABLE student_verifications (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    document_filename VARCHAR(255) NULL,
    document_mime_type VARCHAR(80) NULL,
    document_size_bytes BIGINT UNSIGNED NULL,
    document_sha256 CHAR(64) NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'PURGED') NOT NULL DEFAULT 'PENDING',
    reviewer_admin_id BIGINT UNSIGNED NULL,
    review_notes VARCHAR(500) NULL,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL DEFAULT NULL,
    document_deleted_at TIMESTAMP NULL DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_sv_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_sv_reviewer FOREIGN KEY (reviewer_admin_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_sv_user_status (user_id, status),
    INDEX idx_sv_status_submitted (status, submitted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. USER PROFILES
-- ----------------------------------------------------------------------------
CREATE TABLE user_profiles (
    user_id BIGINT UNSIGNED PRIMARY KEY,
    profile_picture_path VARCHAR(255) NULL,
    bio VARCHAR(500) NULL,
    campus_location VARCHAR(150) NULL,
    show_phone_to_verified BOOLEAN NOT NULL DEFAULT FALSE,
    show_email_to_verified BOOLEAN NOT NULL DEFAULT FALSE,
    preferred_contact_method ENUM('IN_APP', 'EMAIL', 'PHONE') NOT NULL DEFAULT 'IN_APP',
    email_notifications_opt_in BOOLEAN NOT NULL DEFAULT FALSE,
    email_unsubscribe_token VARCHAR(64) NULL DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. CATEGORIES
-- ----------------------------------------------------------------------------
CREATE TABLE categories (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(120) NOT NULL,
    description VARCHAR(255) NULL,
    icon_name VARCHAR(60) NOT NULL DEFAULT 'bi-box-seam',
    display_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_categories_name UNIQUE (name),
    CONSTRAINT uq_categories_slug UNIQUE (slug),
    INDEX idx_categories_active_order (is_active, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. LISTINGS (SELL / RENT / GIVEAWAY with Reliable Inventory State)
-- ----------------------------------------------------------------------------
CREATE TABLE listings (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    seller_id BIGINT UNSIGNED NOT NULL,
    category_id INT UNSIGNED NOT NULL,
    title VARCHAR(180) NOT NULL,
    brand_model VARCHAR(120) NULL DEFAULT NULL,
    description TEXT NOT NULL,
    listing_type ENUM('SELL', 'RENT', 'GIVEAWAY') NOT NULL,
    product_condition ENUM('BRAND_NEW', 'LIKE_NEW', 'GOOD', 'FAIR', 'USED') NOT NULL,
    item_age_usage VARCHAR(120) NULL DEFAULT NULL,
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    rental_duration_type ENUM('DAILY', 'WEEKLY', 'MONTHLY', 'CUSTOM') NULL DEFAULT NULL,
    custom_duration_label VARCHAR(80) NULL DEFAULT NULL,
    security_deposit DECIMAL(10, 2) NULL DEFAULT NULL,
    rental_terms TEXT NULL,
    location_campus VARCHAR(150) NOT NULL,
    college_name VARCHAR(160) NOT NULL,
    status ENUM('AVAILABLE', 'RESERVED', 'SOLD', 'RENTED', 'GIVEN_AWAY', 'UNAVAILABLE', 'REMOVED') NOT NULL DEFAULT 'AVAILABLE',
    reserved_by_user_id BIGINT UNSIGNED NULL DEFAULT NULL,
    reserved_until TIMESTAMP NULL DEFAULT NULL,
    relisted_from_listing_id BIGINT UNSIGNED NULL DEFAULT NULL,
    is_demo BOOLEAN NOT NULL DEFAULT FALSE,
    age_consent_confirmed BOOLEAN NOT NULL DEFAULT TRUE,
    view_count INT UNSIGNED NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_listings_seller FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_listings_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    CONSTRAINT fk_listings_reserved_by FOREIGN KEY (reserved_by_user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_listings_relisted FOREIGN KEY (relisted_from_listing_id) REFERENCES listings(id) ON DELETE SET NULL,
    CONSTRAINT chk_listings_price_nonneg CHECK (price >= 0.00),
    INDEX idx_listings_discovery (status, listing_type, category_id, created_at),
    INDEX idx_listings_seller_status (seller_id, status),
    INDEX idx_listings_college_campus (college_name, location_campus),
    INDEX idx_listings_price (price),
    INDEX idx_listings_reserved_until (status, reserved_until)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. LISTING IMAGES
-- ----------------------------------------------------------------------------
CREATE TABLE listing_images (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    image_path VARCHAR(255) NOT NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_li_listing FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE CASCADE,
    INDEX idx_li_listing_order (listing_id, is_primary, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. RENTAL REQUESTS
-- ----------------------------------------------------------------------------
CREATE TABLE rental_requests (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    renter_id BIGINT UNSIGNED NOT NULL,
    owner_id BIGINT UNSIGNED NOT NULL,
    duration_type ENUM('DAILY', 'WEEKLY', 'MONTHLY', 'CUSTOM') NOT NULL,
    duration_count INT UNSIGNED NOT NULL DEFAULT 1,
    start_date DATE NOT NULL,
    expected_return_date DATE NOT NULL,
    actual_return_date DATE NULL DEFAULT NULL,
    agreed_rental_price DECIMAL(10, 2) NOT NULL,
    security_deposit DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    message VARCHAR(600) NULL,
    status ENUM('PENDING', 'APPROVED', 'ACTIVE', 'COMPLETED', 'REJECTED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    owner_response VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_rr_listing FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE RESTRICT,
    CONSTRAINT fk_rr_renter FOREIGN KEY (renter_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_rr_owner FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT chk_rr_dates CHECK (expected_return_date >= start_date),
    INDEX idx_rr_listing_status (listing_id, status),
    INDEX idx_rr_renter (renter_id, status),
    INDEX idx_rr_owner (owner_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. TRANSACTION REQUESTS (SELL Purchase / GIVEAWAY Claim Requests)
-- ----------------------------------------------------------------------------
CREATE TABLE transaction_requests (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    requester_id BIGINT UNSIGNED NOT NULL,
    owner_id BIGINT UNSIGNED NOT NULL,
    request_type ENUM('BUY', 'GIVEAWAY_CLAIM') NOT NULL,
    offered_price DECIMAL(10, 2) NULL DEFAULT NULL,
    message VARCHAR(600) NULL,
    status ENUM('PENDING', 'ACCEPTED', 'COMPLETED', 'REJECTED', 'CANCELLED', 'EXPIRED') NOT NULL DEFAULT 'PENDING',
    expires_at TIMESTAMP NULL DEFAULT NULL,
    owner_response VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_tr_listing FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE RESTRICT,
    CONSTRAINT fk_tr_requester FOREIGN KEY (requester_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_tr_owner FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_tr_listing_status (listing_id, status),
    INDEX idx_tr_requester (requester_id, status),
    INDEX idx_tr_owner (owner_id, status),
    INDEX idx_tr_expires (status, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 9. TRANSACTIONS (Authoritative Ledger of Completed & Active Deals)
-- ----------------------------------------------------------------------------
CREATE TABLE transactions (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NOT NULL,
    seller_id BIGINT UNSIGNED NOT NULL,
    buyer_id BIGINT UNSIGNED NOT NULL,
    transaction_type ENUM('SELL', 'RENT', 'GIVEAWAY') NOT NULL,
    transaction_request_id BIGINT UNSIGNED NULL DEFAULT NULL,
    rental_request_id BIGINT UNSIGNED NULL DEFAULT NULL,
    amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    security_deposit DECIMAL(10, 2) NULL DEFAULT NULL,
    status ENUM('RESERVED', 'ACTIVE', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'RESERVED',
    handover_notes VARCHAR(300) NULL,
    completed_at TIMESTAMP NULL DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_tx_listing FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE RESTRICT,
    CONSTRAINT fk_tx_seller FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_tx_buyer FOREIGN KEY (buyer_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_tx_tr FOREIGN KEY (transaction_request_id) REFERENCES transaction_requests(id) ON DELETE SET NULL,
    CONSTRAINT fk_tx_rr FOREIGN KEY (rental_request_id) REFERENCES rental_requests(id) ON DELETE SET NULL,
    INDEX idx_tx_seller (seller_id, status),
    INDEX idx_tx_buyer (buyer_id, status),
    INDEX idx_tx_listing (listing_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 10. MESSAGES (Student-to-Student Internal Messaging)
-- ----------------------------------------------------------------------------
CREATE TABLE messages (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    listing_id BIGINT UNSIGNED NULL DEFAULT NULL,
    sender_id BIGINT UNSIGNED NOT NULL,
    receiver_id BIGINT UNSIGNED NOT NULL,
    body TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_msg_listing FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE SET NULL,
    CONSTRAINT fk_msg_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_receiver FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_msg_participants (sender_id, receiver_id, created_at),
    INDEX idx_msg_receiver_unread (receiver_id, is_read, created_at),
    INDEX idx_msg_listing (listing_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 11. SAVED LISTINGS
-- ----------------------------------------------------------------------------
CREATE TABLE saved_listings (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    listing_id BIGINT UNSIGNED NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_saved_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_listing FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE CASCADE,
    CONSTRAINT uq_saved_user_listing UNIQUE (user_id, listing_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 12. REVIEWS
-- ----------------------------------------------------------------------------
CREATE TABLE reviews (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    transaction_id BIGINT UNSIGNED NOT NULL,
    reviewer_id BIGINT UNSIGNED NOT NULL,
    reviewee_id BIGINT UNSIGNED NOT NULL,
    listing_id BIGINT UNSIGNED NOT NULL,
    rating TINYINT UNSIGNED NOT NULL,
    comment VARCHAR(600) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_rev_tx FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE,
    CONSTRAINT fk_rev_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_rev_reviewee FOREIGN KEY (reviewee_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_rev_listing FOREIGN KEY (listing_id) REFERENCES listings(id) ON DELETE CASCADE,
    CONSTRAINT uq_rev_tx_reviewer UNIQUE (transaction_id, reviewer_id),
    CONSTRAINT chk_rev_rating CHECK (rating >= 1 AND rating <= 5),
    INDEX idx_rev_reviewee (reviewee_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 13. REPORTS
-- ----------------------------------------------------------------------------
CREATE TABLE reports (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    reporter_id BIGINT UNSIGNED NOT NULL,
    reported_listing_id BIGINT UNSIGNED NULL DEFAULT NULL,
    reported_user_id BIGINT UNSIGNED NULL DEFAULT NULL,
    reason VARCHAR(100) NOT NULL,
    details VARCHAR(800) NULL,
    status ENUM('OPEN', 'UNDER_REVIEW', 'RESOLVED', 'DISMISSED') NOT NULL DEFAULT 'OPEN',
    reviewed_by_admin_id BIGINT UNSIGNED NULL DEFAULT NULL,
    resolution_notes VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_rep_reporter FOREIGN KEY (reporter_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_rep_listing FOREIGN KEY (reported_listing_id) REFERENCES listings(id) ON DELETE SET NULL,
    CONSTRAINT fk_rep_user FOREIGN KEY (reported_user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_rep_admin FOREIGN KEY (reviewed_by_admin_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_rep_status (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 14. NOTIFICATIONS
-- ----------------------------------------------------------------------------
CREATE TABLE notifications (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(500) NOT NULL,
    link_url VARCHAR(255) NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notif_user_unread (user_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 15. ADMIN AUDIT LOGS
-- ----------------------------------------------------------------------------
CREATE TABLE admin_audit_logs (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    admin_id BIGINT UNSIGNED NOT NULL,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(50) NOT NULL,
    target_id BIGINT UNSIGNED NULL DEFAULT NULL,
    details TEXT NULL,
    ip_address VARCHAR(64) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_admin FOREIGN KEY (admin_id) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_audit_admin_time (admin_id, created_at),
    INDEX idx_audit_action (action, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 16. PASSWORD RESET TOKENS (Time-Limited, Single-Use, Hashed Storage)
-- ----------------------------------------------------------------------------
CREATE TABLE password_reset_tokens (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    token_hash CHAR(64) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP NULL DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_prt_token_hash UNIQUE (token_hash),
    INDEX idx_prt_user_exp (user_id, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 17. DATA DELETION REQUESTS (Right to Erasure / Account Deletion Workflow)
-- ----------------------------------------------------------------------------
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

-- ----------------------------------------------------------------------------
-- 18. SCHEMA MIGRATIONS LEDGER
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS schema_migrations (
    version VARCHAR(32) PRIMARY KEY,
    description VARCHAR(200) NOT NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO schema_migrations (version, description) VALUES
('V1', 'Initial normalized 16-table Campus Reuse schema'),
('V2', 'Data minimization, age consent, email unsubscribe, and data deletion requests'),
('V3', 'Admin username login, Google OAuth 2.0, rich product details, uploaded-only marketplace');

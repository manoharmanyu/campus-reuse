-- ============================================================================
-- Migration V4: Clean Production Empty State
-- Removes all pre-seeded demo student accounts, verifications, notifications,
-- listings, transactions, and placeholder admin so ONLY the real administrator
-- (kodurupavithra06@gmail.com / Adminpavitra) and the 14 categories exist
-- until real users sign up.
-- ============================================================================

USE campus_reuse;

DELETE FROM reviews;
DELETE FROM reports;
DELETE FROM saved_listings;
DELETE FROM messages;
DELETE FROM notifications;
DELETE FROM transactions;
DELETE FROM transaction_requests;
DELETE FROM rental_requests;
DELETE FROM listing_images;
DELETE FROM listings;
DELETE FROM data_deletion_requests;
DELETE FROM password_reset_tokens;
DELETE FROM student_verifications;
DELETE FROM admin_audit_logs;

-- Remove all demo / non-Pavitra accounts (profiles cascade via FK)
DELETE FROM users WHERE college_email != 'kodurupavithra06@gmail.com';

INSERT IGNORE INTO schema_migrations (version, description)
VALUES ('V4', 'Clean empty production state with zero demo users or records until users sign up');

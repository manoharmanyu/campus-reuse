-- ============================================================================
-- CAMPUS REUSE - Clean Production Seed Data
-- Contains ONLY:
--   - All 14 mandatory product categories
--   - Administrator account (kodurupavithra06@gmail.com / Adminpavitra)
-- ZERO pre-seeded students, verifications, listings, reviews, or transactions.
-- All student/product sections remain empty until real users sign up.
-- ============================================================================

USE campus_reuse;

-- 1. All 14 Required Product Categories
INSERT INTO categories (id, name, slug, description, icon_name, display_order, is_active) VALUES
(1,  'Electronics',                'electronics',               'Calculators, headphones, power banks, monitors, and campus gadgets', 'bi-cpu',               1,  TRUE),
(2,  'Laptops & Computers',        'laptops-computers',         'Laptops, keyboards, mice, USB hubs, and computer accessories',       'bi-laptop',            2,  TRUE),
(3,  'Mobile Phones & Accessories','mobile-phones-accessories', 'Smartphones, cases, chargers, and audio accessories',                'bi-phone',             3,  TRUE),
(4,  'Books & Study Materials',    'books-study-materials',     'Semester textbooks, reference manuals, GATE/GRE prep, and notes',    'bi-book',              4,  TRUE),
(5,  'Engineering Equipment',      'engineering-equipment',     'Drafters, drawing boards, multimeters, Arduino & robotics kits',     'bi-tools',             5,  TRUE),
(6,  'Lab Equipment',              'lab-equipment',             'Lab coats, safety goggles, dissection kits, and lab instruments',    'bi-eyedropper',        6,  TRUE),
(7,  'Furniture',                  'furniture',                 'Study tables, ergonomic chairs, bookshelves, and storage racks',     'bi-lamp',              7,  TRUE),
(8,  'Hostel Essentials',          'hostel-essentials',         'Electric kettles, desk lamps, buckets, bedding, and extension cords','bi-house-heart',       8,  TRUE),
(9,  'Clothing',                   'clothing',                  'Campus hoodies, formal interview blazers, winter wear, raincoats',   'bi-bag',               9,  TRUE),
(10, 'Sports Equipment',           'sports-equipment',          'Badminton rackets, cricket bats, footballs, yoga mats, gym gear',    'bi-trophy',            10, TRUE),
(11, 'Musical Instruments',        'musical-instruments',       'Acoustic guitars, keyboards, ukuleles, and studio microphones',      'bi-music-note-beamed', 11, TRUE),
(12, 'Cycles & Transportation',    'cycles-transportation',     'Campus bicycles, helmets, locks, and cycle pumps',                   'bi-bicycle',           12, TRUE),
(13, 'Stationery',                 'stationery',                'Notebooks, art pads, technical pens, folders, and exam boards',      'bi-pencil-square',     13, TRUE),
(14, 'Other',                      'other',                     'Miscellaneous campus utilities and student essentials',              'bi-box-seam',          14, TRUE);

-- 2. Administrator Account ONLY (BCrypt cost 12)
INSERT INTO users (id, full_name, username, college_email, personal_email, mobile_number, college_name, department, course_degree, academic_year, student_roll_number, password_hash, role, account_status, is_demo, age_consent_confirmed) VALUES
(1, 'Pavitra Koduru (Admin)', 'Adminpavitra', 'kodurupavithra06@gmail.com', NULL, '+91 90000 00002',
 'Campus Reuse Central Administration', 'Administration', 'Staff', 'Admin', 'ADMIN-PAVITRA',
 '$2a$12$udx21z.P1HKmJCbX.jMqV.wFdQqhBm1yWS/SqPF7hCexU3mPq0p2C', 'ADMIN', 'VERIFIED', FALSE, TRUE);

INSERT INTO user_profiles (user_id, bio, campus_location, show_phone_to_verified, show_email_to_verified, preferred_contact_method, email_notifications_opt_in, email_unsubscribe_token) VALUES
(1, 'Campus Reuse Platform Administrator', 'Admin Office', FALSE, FALSE, 'IN_APP', FALSE, SHA2('admin-1-unsub', 256));

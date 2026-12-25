package com.campusreuse;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.dao.*;
import com.campusreuse.model.*;
import com.campusreuse.service.*;
import com.campusreuse.util.PasswordUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CampusReuseServiceTest {

    private static Path tempStorageRoot;
    private static HikariDataSource testDs;

    private final AuthService authService = new AuthService();
    private final VerificationService verificationService = new VerificationService();
    private final ListingService listingService = new ListingService();
    private final TransactionService transactionService = new TransactionService();
    private final MessageService messageService = new MessageService();
    private final AdminService adminService = new AdminService();
    private final ListingDAO listingDAO = new ListingDAO();
    private final UserDAO userDAO = new UserDAO();
    private final StudentVerificationDAO verificationDAO = new StudentVerificationDAO();

    @BeforeAll
    static void setupTestEnvironment() throws Exception {
        tempStorageRoot = Files.createTempDirectory("campus-reuse-test-");
        System.setProperty("campusreuse.storage.public.uploads.dir", tempStorageRoot.resolve("public").toString());
        System.setProperty("campusreuse.storage.private.verifications.dir", tempStorageRoot.resolve("private").toString());

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl("jdbc:h2:mem:campus_reuse_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        cfg.setUsername("sa");
        cfg.setPassword("");
        testDs = new HikariDataSource(cfg);
        DatabaseConfig.setDataSourceForTests(testDs);

        initH2Schema();
    }

    @AfterAll
    static void teardown() {
        DatabaseConfig.shutdown();
    }

    static void initH2Schema() throws Exception {
        try (Connection conn = DatabaseConfig.getConnection(); Statement st = conn.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("""
                CREATE TABLE users (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    full_name VARCHAR(120) NOT NULL,
                    username VARCHAR(80) UNIQUE,
                    college_email VARCHAR(160) NOT NULL UNIQUE,
                    personal_email VARCHAR(160) NULL,
                    mobile_number VARCHAR(20) NOT NULL,
                    college_name VARCHAR(160) NOT NULL,
                    department VARCHAR(120) NOT NULL,
                    course_degree VARCHAR(120) NOT NULL,
                    academic_year VARCHAR(40) NOT NULL,
                    student_roll_number VARCHAR(60) NOT NULL,
                    password_hash VARCHAR(255) NOT NULL,
                    google_id VARCHAR(128) UNIQUE,
                    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
                    account_status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',
                    failed_login_attempts INT NOT NULL DEFAULT 0,
                    locked_until TIMESTAMP NULL,
                    is_demo BOOLEAN NOT NULL DEFAULT FALSE,
                    age_consent_confirmed BOOLEAN NOT NULL DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE (college_name, student_roll_number)
                );
                CREATE TABLE student_verifications (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    document_filename VARCHAR(255),
                    document_mime_type VARCHAR(80),
                    document_size_bytes BIGINT,
                    document_sha256 CHAR(64),
                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    reviewer_admin_id BIGINT NULL,
                    review_notes VARCHAR(500),
                    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    reviewed_at TIMESTAMP NULL,
                    document_deleted_at TIMESTAMP NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
                CREATE TABLE user_profiles (
                    user_id BIGINT PRIMARY KEY,
                    profile_picture_path VARCHAR(255),
                    bio VARCHAR(500),
                    campus_location VARCHAR(150),
                    show_phone_to_verified BOOLEAN DEFAULT FALSE,
                    show_email_to_verified BOOLEAN DEFAULT FALSE,
                    preferred_contact_method VARCHAR(20) DEFAULT 'IN_APP',
                    email_notifications_opt_in BOOLEAN DEFAULT FALSE,
                    email_unsubscribe_token VARCHAR(64),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
                CREATE TABLE categories (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL UNIQUE,
                    slug VARCHAR(120) NOT NULL UNIQUE,
                    description VARCHAR(255),
                    icon_name VARCHAR(60) DEFAULT 'bi-box-seam',
                    display_order INT DEFAULT 0,
                    is_active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
                CREATE TABLE listings (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    seller_id BIGINT NOT NULL,
                    category_id INT NOT NULL,
                    title VARCHAR(180) NOT NULL,
                    brand_model VARCHAR(120),
                    description TEXT NOT NULL,
                    listing_type VARCHAR(20) NOT NULL,
                    product_condition VARCHAR(20) NOT NULL,
                    item_age_usage VARCHAR(120),
                    price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                    rental_duration_type VARCHAR(20),
                    custom_duration_label VARCHAR(80),
                    security_deposit DECIMAL(10,2),
                    rental_terms TEXT,
                    location_campus VARCHAR(150) NOT NULL,
                    college_name VARCHAR(160) NOT NULL,
                    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
                    reserved_by_user_id BIGINT NULL,
                    reserved_until TIMESTAMP NULL,
                    relisted_from_listing_id BIGINT NULL,
                    is_demo BOOLEAN DEFAULT FALSE,
                    view_count INT DEFAULT 0,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (seller_id) REFERENCES users(id),
                    FOREIGN KEY (category_id) REFERENCES categories(id)
                );
                CREATE TABLE listing_images (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    listing_id BIGINT NOT NULL,
                    image_path VARCHAR(255) NOT NULL,
                    is_primary BOOLEAN DEFAULT FALSE,
                    display_order INT DEFAULT 0,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (listing_id) REFERENCES listings(id)
                );
                CREATE TABLE rental_requests (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    listing_id BIGINT NOT NULL,
                    renter_id BIGINT NOT NULL,
                    owner_id BIGINT NOT NULL,
                    duration_type VARCHAR(20) NOT NULL,
                    duration_count INT NOT NULL DEFAULT 1,
                    start_date DATE NOT NULL,
                    expected_return_date DATE NOT NULL,
                    actual_return_date DATE NULL,
                    agreed_rental_price DECIMAL(10,2) NOT NULL,
                    security_deposit DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                    message VARCHAR(600),
                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    owner_response VARCHAR(500),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (listing_id) REFERENCES listings(id)
                );
                CREATE TABLE transaction_requests (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    listing_id BIGINT NOT NULL,
                    requester_id BIGINT NOT NULL,
                    owner_id BIGINT NOT NULL,
                    request_type VARCHAR(20) NOT NULL,
                    offered_price DECIMAL(10,2),
                    message VARCHAR(600),
                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    expires_at TIMESTAMP NULL,
                    owner_response VARCHAR(500),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (listing_id) REFERENCES listings(id)
                );
                CREATE TABLE transactions (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    listing_id BIGINT NOT NULL,
                    seller_id BIGINT NOT NULL,
                    buyer_id BIGINT NOT NULL,
                    transaction_type VARCHAR(20) NOT NULL,
                    transaction_request_id BIGINT NULL,
                    rental_request_id BIGINT NULL,
                    amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                    security_deposit DECIMAL(10,2),
                    status VARCHAR(20) NOT NULL DEFAULT 'RESERVED',
                    handover_notes VARCHAR(300),
                    completed_at TIMESTAMP NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
                CREATE TABLE messages (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    listing_id BIGINT NULL,
                    sender_id BIGINT NOT NULL,
                    receiver_id BIGINT NOT NULL,
                    body TEXT NOT NULL,
                    is_read BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
                CREATE TABLE saved_listings (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    listing_id BIGINT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE (user_id, listing_id)
                );
                CREATE TABLE reviews (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    transaction_id BIGINT NOT NULL,
                    reviewer_id BIGINT NOT NULL,
                    reviewee_id BIGINT NOT NULL,
                    listing_id BIGINT NOT NULL,
                    rating INT NOT NULL,
                    comment VARCHAR(600),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE (transaction_id, reviewer_id)
                );
                CREATE TABLE reports (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    reporter_id BIGINT NOT NULL,
                    reported_listing_id BIGINT NULL,
                    reported_user_id BIGINT NULL,
                    reason VARCHAR(100) NOT NULL,
                    details VARCHAR(800),
                    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
                    reviewed_by_admin_id BIGINT NULL,
                    resolution_notes VARCHAR(500),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
                CREATE TABLE notifications (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    type VARCHAR(50) NOT NULL,
                    title VARCHAR(150) NOT NULL,
                    message VARCHAR(500) NOT NULL,
                    link_url VARCHAR(255),
                    is_read BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
                CREATE TABLE admin_audit_logs (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    admin_id BIGINT NOT NULL,
                    action VARCHAR(100) NOT NULL,
                    target_type VARCHAR(50) NOT NULL,
                    target_id BIGINT NULL,
                    details TEXT,
                    ip_address VARCHAR(64),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
                CREATE TABLE password_reset_tokens (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    token_hash CHAR(64) NOT NULL UNIQUE,
                    expires_at TIMESTAMP NOT NULL,
                    used_at TIMESTAMP NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
                CREATE TABLE data_deletion_requests (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    reason VARCHAR(500),
                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    processed_by_admin_id BIGINT NULL,
                    admin_notes VARCHAR(500),
                    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    processed_at TIMESTAMP NULL
                );
                """);

            // Seed 1 admin + 2 categories
            st.execute("INSERT INTO categories (id, name, slug, icon_name, display_order) VALUES (1, 'Books & Study Materials', 'books', 'bi-book', 1), (2, 'Cycles & Transportation', 'cycles', 'bi-bicycle', 2)");
            String adminHash = PasswordUtil.hashPassword("AdminPass123");
            try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO users (id, full_name, username, college_email, personal_email, mobile_number,
                    college_name, department, course_degree, academic_year, student_roll_number,
                    password_hash, role, account_status)
                    VALUES (100, 'Test Admin', 'Adminpavitra', 'kodurupavithra06@gmail.com', 'admin@gmail.com', '+91 9000000000',
                    'Test Univ', 'Admin', 'Staff', 'Staff', 'ADM-1', ?, 'ADMIN', 'VERIFIED')
                    """)) {
                ps.setString(1, adminHash);
                ps.executeUpdate();
            }
        }
    }

    static byte[] validPngBytes() throws Exception {
        BufferedImage img = new BufferedImage(120, 90, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(18, 60, 47));
        g.fillRect(0, 0, 120, 90);
        g.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    private static long studentAId;
    private static long studentBId;
    private static long studentCId;

    @Test
    @Order(1)
    void testRegistrationDuplicatePreventionAndVerificationWorkflow() throws Exception {
        byte[] idPng = validPngBytes();

        // Register Student A -> starts PENDING_VERIFICATION
        User a = authService.registerStudent("Alice Campus", "alice@test.edu", "alice@gmail.com",
                "+91 9876543210", "NIT Campus", "CSE", "B.Tech", "3rd Year", "23CS01",
                "CampusPass1", "CampusPass1", new ByteArrayInputStream(idPng));
        studentAId = a.getId();
        assertEquals(Enums.AccountStatus.PENDING_VERIFICATION, a.getAccountStatus());
        assertEquals(Enums.Role.STUDENT, a.getRole());

        // Duplicate account prevention (same college email)
        ServiceException dup = assertThrows(ServiceException.class, () ->
                authService.registerStudent("Alice Clone", "alice@test.edu", "clone@gmail.com",
                        "+91 9876543219", "NIT Campus", "CSE", "B.Tech", "3rd Year", "23CS99",
                        "CampusPass1", "CampusPass1", new ByteArrayInputStream(idPng)));
        assertEquals(409, dup.getStatusCode());

        // Unverified student CANNOT create a listing
        ServiceException unverified = assertThrows(ServiceException.class, () ->
                listingService.createListing(studentAId, 1, "Algorithms Book", "Clean CLRS 4th edition book",
                        Enums.ListingType.SELL, Enums.ProductCondition.LIKE_NEW, BigDecimal.valueOf(500),
                        null, null, null, null, "Hostel A", List.of("/media/listings/a.jpg")));
        assertEquals(403, unverified.getStatusCode());

        // Admin approves Student A
        StudentVerification verA = verificationDAO.findLatestByUserId(studentAId).orElseThrow();
        assertNotNull(verA.getDocumentFilename());
        verificationService.reviewVerification(100L, verA.getId(), true, "Looks valid", "127.0.0.1");
        assertEquals(Enums.AccountStatus.VERIFIED, userDAO.findById(studentAId).orElseThrow().getAccountStatus());

        // Retention purge deletes private ID file securely
        assertTrue(verificationService.purgeSingleVerificationDocument(100L, verA.getId(), "127.0.0.1", "Test purge"));
        assertNull(verificationDAO.findById(verA.getId()).orElseThrow().getDocumentFilename());

        // Register Student B (verify) and Student C (reject then re-verify)
        User b = authService.registerStudent("Bob Buyer", "bob@test.edu", "bob@gmail.com",
                "+91 9876543211", "NIT Campus", "ECE", "B.Tech", "2nd Year", "24EC02",
                "CampusPass1", "CampusPass1", new ByteArrayInputStream(idPng));
        studentBId = b.getId();
        verificationService.reviewVerification(100L, verificationDAO.findLatestByUserId(studentBId).orElseThrow().getId(), true, "OK", "127.0.0.1");

        User c = authService.registerStudent("Charlie Competitor", "charlie@test.edu", "charlie@gmail.com",
                "+91 9876543212", "NIT Campus", "ME", "B.Tech", "1st Year", "25ME03",
                "CampusPass1", "CampusPass1", new ByteArrayInputStream(idPng));
        studentCId = c.getId();
        verificationService.reviewVerification(100L, verificationDAO.findLatestByUserId(studentCId).orElseThrow().getId(), false, "Blurry photo", "127.0.0.1");
        assertEquals(Enums.AccountStatus.REJECTED, userDAO.findById(studentCId).orElseThrow().getAccountStatus());

        // Resubmit & approve Student C
        verificationService.resubmitStudentId(studentCId, new ByteArrayInputStream(idPng));
        assertEquals(Enums.AccountStatus.PENDING_VERIFICATION, userDAO.findById(studentCId).orElseThrow().getAccountStatus());
        verificationService.reviewVerification(100L, verificationDAO.findLatestByUserId(studentCId).orElseThrow().getId(), true, "Clear now", "127.0.0.1");
    }

    @Test
    @Order(2)
    void testSellWorkflowDuplicateReservationPreventionSoldLockAndRelist() throws Exception {
        Listing item = listingService.createListing(studentAId, 1, "CLRS Algorithms Textbook",
                "Third edition hardcover with zero torn pages and clean margins.",
                Enums.ListingType.SELL, Enums.ProductCondition.LIKE_NEW, BigDecimal.valueOf(650),
                null, null, null, null, "Central Library", List.of("/media/listings/clrs.jpg"));
        assertEquals(Enums.ListingStatus.AVAILABLE, item.getStatus());

        // IDOR check: Student B cannot edit Student A's listing
        ServiceException idor = assertThrows(ServiceException.class, () ->
                listingService.editListing(studentBId, item.getId(), 1, "Hijacked Title",
                        "Malicious edit attempt description", Enums.ProductCondition.USED,
                        BigDecimal.valueOf(10), null, null, null, null, "Nowhere", List.of()));
        assertEquals(403, idor.getStatusCode());

        // Both Student B and Student C send purchase requests
        TransactionRequest reqB = transactionService.createPurchaseOrClaimRequest(studentBId, item.getId(), BigDecimal.valueOf(650), "I can buy today");
        TransactionRequest reqC = transactionService.createPurchaseOrClaimRequest(studentCId, item.getId(), BigDecimal.valueOf(650), "Me too!");

        // Owner accepts B -> listing becomes RESERVED, C is auto-rejected
        transactionService.respondToTransactionRequest(studentAId, reqB.getId(), true, "Meet at 5 PM");
        assertEquals(Enums.ListingStatus.RESERVED, listingDAO.findById(item.getId()).orElseThrow().getStatus());

        // Accepting C or creating new request on RESERVED item must FAIL (conflict)
        assertThrows(ServiceException.class, () ->
                transactionService.respondToTransactionRequest(studentAId, reqC.getId(), true, "Double sell attempt"));
        assertThrows(ServiceException.class, () ->
                transactionService.createPurchaseOrClaimRequest(studentCId, item.getId(), BigDecimal.valueOf(700), "Steal"));

        // Owner completes handover -> listing automatically becomes SOLD
        transactionService.completeTransactionRequest(studentAId, reqB.getId(), "Handed over at library");
        assertEquals(Enums.ListingStatus.SOLD, listingDAO.findById(item.getId()).orElseThrow().getStatus());

        // Owner CANNOT toggle SOLD item back to AVAILABLE directly
        ServiceException toggleBlocked = assertThrows(ServiceException.class, () ->
                listingService.updateOwnerAvailability(studentAId, item.getId(), Enums.ListingStatus.AVAILABLE));
        assertEquals(409, toggleBlocked.getStatusCode());

        // Default marketplace search MUST NOT return SOLD items
        ListingFilter defaultFilter = new ListingFilter();
        defaultFilter.setQuery("CLRS Algorithms");
        assertTrue(listingDAO.search(defaultFilter).isEmpty());

        // Authorized relisting creates a fresh AVAILABLE listing linked to original
        Listing relisted = listingService.relistCompletedItem(studentAId, item.getId());
        assertNotEquals(item.getId(), relisted.getId());
        assertEquals(Enums.ListingStatus.AVAILABLE, relisted.getStatus());
        assertEquals(item.getId(), relisted.getRelistedFromListingId());
    }

    @Test
    @Order(3)
    void testRentalWorkflowAndActiveRentalLock() throws Exception {
        Listing bike = listingService.createListing(studentAId, 2, "Hybrid Campus Cycle",
                "21-speed green hybrid cycle with lock and helmet.",
                Enums.ListingType.RENT, Enums.ProductCondition.GOOD, BigDecimal.valueOf(400),
                Enums.RentalDurationType.MONTHLY, null, BigDecimal.valueOf(800),
                "Keep locked in hostel rack.", "Hostel 4", List.of("/media/listings/bike.jpg"));

        LocalDate start = LocalDate.now().plusDays(1);
        LocalDate end = start.plusDays(30);
        RentalRequest rr = transactionService.createRentalRequest(studentBId, bike.getId(),
                Enums.RentalDurationType.MONTHLY, 1, start, end, "Need for semester commute");

        // Owner approves -> listing becomes RENTED
        transactionService.respondToRentalRequest(studentAId, rr.getId(), true, "Approved!");
        assertEquals(Enums.ListingStatus.RENTED, listingDAO.findById(bike.getId()).orElseThrow().getStatus());

        // Cannot accept overlapping rental or manually mark available while active rental exists
        assertThrows(ServiceException.class, () ->
                transactionService.createRentalRequest(studentCId, bike.getId(),
                        Enums.RentalDurationType.WEEKLY, 1, start.plusDays(2), start.plusDays(9), "Overlap"));
        assertThrows(ServiceException.class, () ->
                listingService.updateOwnerAvailability(studentAId, bike.getId(), Enums.ListingStatus.AVAILABLE));

        // Owner confirms return -> listing returns to AVAILABLE
        transactionService.completeRental(studentAId, rr.getId(), "Returned cleanly");
        assertEquals(Enums.ListingStatus.AVAILABLE, listingDAO.findById(bike.getId()).orElseThrow().getStatus());
    }

    @Test
    @Order(4)
    void testGiveawayWorkflowAndReservationTimeoutExpiry() throws Exception {
        Listing lamp = listingService.createListing(studentAId, 1, "Free Desk Lamp",
                "Sturdy warm LED study lamp for freshmen.",
                Enums.ListingType.GIVEAWAY, Enums.ProductCondition.FAIR, BigDecimal.ZERO,
                null, null, null, null, "Hostel B", List.of("/media/listings/lamp.jpg"));

        TransactionRequest claim = transactionService.createPurchaseOrClaimRequest(studentBId, lamp.getId(), null, "Would love this!");
        transactionService.respondToTransactionRequest(studentAId, claim.getId(), true, "Come collect");
        assertEquals(Enums.ListingStatus.RESERVED, listingDAO.findById(lamp.getId()).orElseThrow().getStatus());

        // Simulate expired reservation timeout
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE listings SET reserved_until = ? WHERE id = ?")) {
            ps.setTimestamp(1, new Timestamp(System.currentTimeMillis() - 60_000L));
            ps.setLong(2, lamp.getId());
            ps.executeUpdate();
        }
        int released = transactionService.releaseExpiredReservations();
        assertEquals(1, released);
        assertEquals(Enums.ListingStatus.AVAILABLE, listingDAO.findById(lamp.getId()).orElseThrow().getStatus());

        // Now complete giveaway cleanly with Student C
        TransactionRequest claimC = transactionService.createPurchaseOrClaimRequest(studentCId, lamp.getId(), null, "Ready now!");
        transactionService.respondToTransactionRequest(studentAId, claimC.getId(), true, "Yours");
        transactionService.completeTransactionRequest(studentAId, claimC.getId(), "Handed over");
        assertEquals(Enums.ListingStatus.GIVEN_AWAY, listingDAO.findById(lamp.getId()).orElseThrow().getStatus());
    }

    @Test
    @Order(5)
    void testLoginLockoutAndSingleUsePasswordResetToken() throws Exception {
        // Trigger 5 failed logins -> account lockout
        for (int i = 0; i < 5; i++) {
            assertThrows(ServiceException.class, () -> authService.authenticate("bob@test.edu", "WrongPass9", false));
        }
        ServiceException locked = assertThrows(ServiceException.class, () ->
                authService.authenticate("bob@test.edu", "CampusPass1", false));
        assertEquals(429, locked.getStatusCode());

        // Single-use password reset token resets password AND clears lockout
        Optional<String> token = authService.createPasswordResetToken("bob@test.edu");
        assertTrue(token.isPresent());
        authService.resetPasswordWithToken(token.get(), "NewSecurePass9", "NewSecurePass9");

        // Reusing same token MUST fail
        assertThrows(ServiceException.class, () ->
                authService.resetPasswordWithToken(token.get(), "AnotherPass9", "AnotherPass9"));

        // Login with new password succeeds
        User authed = authService.authenticate("bob@test.edu", "NewSecurePass9", false);
        assertEquals(studentBId, authed.getId());
    }

    @Test
    @Order(6)
    void testMessagingRateLimitAndAdminSuspension() throws Exception {
        // Send 15 messages (limit) -> 16th must fail with 429
        for (int i = 0; i < 15; i++) {
            messageService.sendMessage(studentAId, studentBId, null, "Campus check-in #" + i);
        }
        ServiceException throttled = assertThrows(ServiceException.class, () ->
                messageService.sendMessage(studentAId, studentBId, null, "Spam #16"));
        assertEquals(429, throttled.getStatusCode());

        // Admin suspends Student C -> Student C can no longer log in
        adminService.setUserSuspended(100L, studentCId, true, "Test suspension", "127.0.0.1");
        ServiceException suspended = assertThrows(ServiceException.class, () ->
                authService.authenticate("charlie@test.edu", "CampusPass1", false));
        assertEquals(403, suspended.getStatusCode());
    }

    @Test
    @Order(7)
    void testComplianceDataMinimizationUnsubscribeAndDeletionRequest() throws Exception {
        byte[] idPng = validPngBytes();
        // Data minimization: registration succeeds with personalEmail = null
        User minimal = authService.registerStudent("Priya Minimal", "priya@test.edu", null,
                "+91 9876543299", "NIT Campus", "IT", "B.Tech", "2nd Year", "24IT99",
                "CampusPass1", "CampusPass1", new ByteArrayInputStream(idPng));
        assertNull(minimal.getPersonalEmail());

        // Email notifications default to opt-in = FALSE (no dark patterns) & one-click unsubscribe token works
        UserProfileDAO profileDAO = new UserProfileDAO();
        UserProfile prof = profileDAO.findByUserId(minimal.getId()).orElseThrow();
        assertFalse(prof.isEmailNotificationsOptIn());
        assertNotNull(prof.getEmailUnsubscribeToken());
        prof.setEmailNotificationsOptIn(true);
        DatabaseConfig.inTransaction(conn -> { profileDAO.upsert(conn, prof); return null; });
        assertTrue(profileDAO.findByUserId(minimal.getId()).orElseThrow().isEmailNotificationsOptIn());

        assertTrue(profileDAO.unsubscribeByToken(prof.getEmailUnsubscribeToken()));
        assertFalse(profileDAO.findByUserId(minimal.getId()).orElseThrow().isEmailNotificationsOptIn());

        // Formal Data Deletion Request creation & duplicate check
        DataDeletionRequestDAO ddrDAO = new DataDeletionRequestDAO();
        DatabaseConfig.inTransaction(conn -> ddrDAO.create(conn, minimal.getId(), "Graduating student"));
        assertTrue(ddrDAO.hasPendingForUser(minimal.getId()));
    }

    @Test
    @Order(8)
    void testAdminLoginByEmailOrUsernameAndUploadedPhotoRequirement() throws Exception {
        // Admin authenticates via BOTH email and username
        User byEmail = authService.authenticate("kodurupavithra06@gmail.com", "AdminPass123", true);
        User byUsername = authService.authenticate("Adminpavitra", "AdminPass123", true);
        assertEquals(100L, byEmail.getId());
        assertEquals(100L, byUsername.getId());

        // Listing without uploaded photo MUST be rejected (no buy provision without uploaded product photo)
        ServiceException noPhoto = assertThrows(ServiceException.class, () ->
                listingService.createListing(studentAId, 1, "No Photo Item", "BrandX",
                        "Trying to list without uploading a product photo",
                        Enums.ListingType.SELL, Enums.ProductCondition.GOOD, "6 months",
                        BigDecimal.valueOf(300), null, null, null, null, "Hostel A", List.of()));
        assertEquals(400, noPhoto.getStatusCode());
    }
}

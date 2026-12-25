package com.campusreuse.service;

import com.campusreuse.config.AppConfig;
import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.dao.*;
import com.campusreuse.model.Enums;
import com.campusreuse.model.StudentVerification;
import com.campusreuse.model.User;
import com.campusreuse.util.PasswordUtil;
import com.campusreuse.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class AuthService {
    private static final Logger LOG = LoggerFactory.getLogger(AuthService.class);

    private final UserDAO userDAO = new UserDAO();
    private final UserProfileDAO profileDAO = new UserProfileDAO();
    private final StudentVerificationDAO verificationDAO = new StudentVerificationDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final PasswordResetTokenDAO resetTokenDAO = new PasswordResetTokenDAO();
    private final FileUploadService fileUploadService = new FileUploadService();

    public User registerStudent(String fullName, String collegeEmail, String personalEmail,
                                String mobileNumber, String collegeName, String department,
                                String courseDegree, String academicYear, String studentRollNumber,
                                String password, String confirmPassword,
                                InputStream studentIdStream) throws SQLException, IOException {

        // Server-side validation of all required registration fields
        if (!ValidationUtil.isValidLength(fullName, 2, 120)) {
            throw new ServiceException(400, "Full name must be between 2 and 120 characters.");
        }
        if (!ValidationUtil.isValidEmail(collegeEmail)) {
            throw new ServiceException(400, "Please provide a valid college email address.");
        }
        // Data minimization: personalEmail is optional; validate only if supplied
        if (!ValidationUtil.isBlank(personalEmail) && !ValidationUtil.isValidEmail(personalEmail)) {
            throw new ServiceException(400, "Personal email format is invalid.");
        }
        if (!ValidationUtil.isValidPhone(mobileNumber)) {
            throw new ServiceException(400, "Please enter a valid mobile number.");
        }
        if (!ValidationUtil.isValidLength(collegeName, 2, 160)) {
            throw new ServiceException(400, "College / University name is required.");
        }
        if (!ValidationUtil.isValidLength(department, 2, 120)) {
            throw new ServiceException(400, "Department is required.");
        }
        if (!ValidationUtil.isValidLength(courseDegree, 2, 120)) {
            throw new ServiceException(400, "Course / Degree is required.");
        }
        if (!ValidationUtil.isValidLength(academicYear, 1, 40)) {
            throw new ServiceException(400, "Academic year is required.");
        }
        if (!ValidationUtil.isValidLength(studentRollNumber, 2, 60)) {
            throw new ServiceException(400, "Student ID / Roll number is required.");
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            throw new ServiceException(400, "Password must be at least 8 characters and include uppercase, lowercase, and a number.");
        }
        if (!password.equals(confirmPassword)) {
            throw new ServiceException(400, "Password and confirm password do not match.");
        }

        // Mandatory Student ID card upload & magic-byte validation BEFORE touching DB
        FileUploadService.StoredDocument storedDoc = fileUploadService.storePrivateStudentId(studentIdStream);

        try {
            return DatabaseConfig.inTransaction(conn -> {
                if (userDAO.existsByCollegeEmailOrRoll(conn, collegeEmail, collegeName, studentRollNumber)) {
                    throw new ServiceException(409, "An account with this college email or student roll number already exists.");
                }

                User user = new User();
                user.setFullName(fullName.trim());
                user.setCollegeEmail(collegeEmail.trim().toLowerCase());
                user.setPersonalEmail(ValidationUtil.isBlank(personalEmail) ? null : personalEmail.trim().toLowerCase());
                user.setMobileNumber(mobileNumber.trim());
                user.setCollegeName(collegeName.trim());
                user.setDepartment(department.trim());
                user.setCourseDegree(courseDegree.trim());
                user.setAcademicYear(academicYear.trim());
                user.setStudentRollNumber(studentRollNumber.trim());
                user.setPasswordHash(PasswordUtil.hashPassword(password));
                // Enforce role=STUDENT and status=PENDING_VERIFICATION strictly on the server
                user.setRole(Enums.Role.STUDENT);
                user.setAccountStatus(Enums.AccountStatus.PENDING_VERIFICATION);
                user.setDemo(false);

                long userId = userDAO.create(conn, user);
                profileDAO.createDefault(conn, userId);

                StudentVerification sv = new StudentVerification();
                sv.setUserId(userId);
                sv.setDocumentFilename(storedDoc.filename());
                sv.setDocumentMimeType(storedDoc.mimeType());
                sv.setDocumentSizeBytes(storedDoc.sizeBytes());
                sv.setDocumentSha256(storedDoc.sha256());
                sv.setStatus(Enums.VerificationStatus.PENDING);
                verificationDAO.create(conn, sv);

                notificationDAO.create(conn, userId, "VERIFICATION_SUBMITTED",
                        "Student ID submitted for verification",
                        "Your student ID card has been securely received. An administrator will review it shortly.",
                        "/verification");

                LOG.info("Registered new student account id={} status=PENDING_VERIFICATION", userId);
                return user;
            });
        } catch (SQLException | RuntimeException ex) {
            // Rollback orphan ID document if DB transaction failed
            fileUploadService.deletePrivateVerificationFile(storedDoc.filename());
            throw ex;
        }
    }

    public User registerGoogleStudent(String googleId, String fullName, String googleEmail,
                                      String mobileNumber, String collegeName, String department,
                                      String courseDegree, String academicYear, String studentRollNumber,
                                      InputStream studentIdStream) throws SQLException, IOException {
        if (ValidationUtil.isBlank(googleId) || !ValidationUtil.isValidEmail(googleEmail)) {
            throw new ServiceException(400, "Invalid Google authentication session. Please try signing in with Google again.");
        }
        String generatedPass = PasswordUtil.generateSecureToken(24) + "Aa1";
        User created = registerStudent(fullName, googleEmail, null, mobileNumber,
                collegeName, department, courseDegree, academicYear, studentRollNumber,
                generatedPass, generatedPass, studentIdStream);
        userDAO.linkGoogleId(created.getId(), googleId);
        created.setGoogleId(googleId);
        return created;
    }

    public User authenticate(String emailOrUsername, String password, boolean requireAdmin) throws SQLException {
        if (ValidationUtil.isBlank(emailOrUsername) || ValidationUtil.isBlank(password)) {
            throw new ServiceException(400, "Email/username and password are required.");
        }

        Optional<User> opt = userDAO.findByEmailOrUsername(emailOrUsername);
        if (opt.isEmpty()) {
            // Mitigate user enumeration with generic message
            throw new ServiceException(401, "Invalid credentials.");
        }

        User user = opt.get();
        if (user.getAccountStatus() == Enums.AccountStatus.SUSPENDED) {
            throw new ServiceException(403, "This account has been suspended. Please contact Campus Reuse support.");
        }

        // Account lockout check
        if (user.getLockedUntil() != null && user.getLockedUntil().after(new Timestamp(System.currentTimeMillis()))) {
            throw new ServiceException(429, "Account temporarily locked due to repeated failed login attempts. Please try again later.");
        }

        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            int attempts = user.getFailedLoginAttempts() + 1;
            int maxAttempts = AppConfig.getMaxLoginAttempts();
            Timestamp lockUntil = null;
            if (attempts >= maxAttempts) {
                lockUntil = new Timestamp(System.currentTimeMillis() + AppConfig.getLoginLockoutMinutes() * 60_000L);
                LOG.warn("Account id={} locked for {} minutes after {} failed logins",
                        user.getId(), AppConfig.getLoginLockoutMinutes(), attempts);
            }
            userDAO.updateLoginFailure(user.getId(), attempts, lockUntil);
            throw new ServiceException(401, "Invalid email or password.");
        }

        if (requireAdmin && user.getRole() != Enums.Role.ADMIN) {
            throw new ServiceException(403, "Administrator privileges are required to sign in here.");
        }

        if (user.getFailedLoginAttempts() > 0 || user.getLockedUntil() != null) {
            userDAO.resetLoginFailures(user.getId());
        }
        return user;
    }

    /**
     * Generates a time-limited (30 min), single-use password reset token.
     * Stores only the SHA-256 hash in the database.
     */
    public Optional<String> createPasswordResetToken(String collegeEmail) throws SQLException {
        if (!ValidationUtil.isValidEmail(collegeEmail)) {
            return Optional.empty();
        }
        Optional<User> opt = userDAO.findByCollegeEmail(collegeEmail);
        if (opt.isEmpty() || opt.get().getAccountStatus() == Enums.AccountStatus.SUSPENDED) {
            return Optional.empty();
        }
        User user = opt.get();
        String rawToken = PasswordUtil.generateSecureToken(32);
        String tokenHash = PasswordUtil.sha256Hex(rawToken);
        Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + 30 * 60_000L);

        DatabaseConfig.inTransaction(conn -> {
            resetTokenDAO.invalidateUnusedForUser(conn, user.getId());
            resetTokenDAO.create(conn, user.getId(), tokenHash, expiresAt);
            return null;
        });
        LOG.info("Generated single-use password reset token for user id={}", user.getId());
        return Optional.of(rawToken);
    }

    public void resetPasswordWithToken(String rawToken, String newPassword, String confirmPassword) throws SQLException {
        if (ValidationUtil.isBlank(rawToken)) {
            throw new ServiceException(400, "Reset token is missing.");
        }
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            throw new ServiceException(400, "Password must be at least 8 characters and include uppercase, lowercase, and a number.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ServiceException(400, "Passwords do not match.");
        }
        String tokenHash = PasswordUtil.sha256Hex(rawToken.trim());
        String newHash = PasswordUtil.hashPassword(newPassword);

        DatabaseConfig.inTransaction(conn -> {
            Optional<Long> userId = resetTokenDAO.consumeValidToken(conn, tokenHash);
            if (userId.isEmpty()) {
                throw new ServiceException(400, "This password reset link is invalid or has expired.");
            }
            userDAO.updatePasswordHash(conn, userId.get(), newHash);
            return null;
        });
    }
}

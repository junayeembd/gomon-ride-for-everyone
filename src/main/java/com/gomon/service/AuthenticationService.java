package com.gomon.service;

import com.gomon.dao.AccountDAO;
import com.gomon.dao.AccountDAO.OTPRecord;
import com.gomon.model.Driver;
import com.gomon.model.User;
import com.gomon.utils.EmailSender;
import com.gomon.utils.OTPGenerator;
import com.gomon.utils.PasswordHasher;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AuthenticationService {

    private final AccountDAO accountDAO = new AccountDAO();

    private static final Set<String> VALID_ACCOUNT_ROLES =
            Set.of(
                    "USER",
                    "DRIVER",
                    "ADMIN",
                    "SUPER_ADMIN");

    // =========================================================
    // OTP CONFIGURATION
    // =========================================================

    private static final int OTP_EXPIRY_MINUTES = 5;

    private static final int MAX_OTP_ATTEMPTS = 5;

    private static final int MAX_OTP_RESENDS = 5;

    private static final int OTP_RESEND_COOLDOWN_SECONDS = 30;

    // =========================================================
    // OTP PURPOSE
    // =========================================================

    public static final String PURPOSE_REGISTRATION = "REGISTRATION";
    public static final String PURPOSE_PASSWORD_RESET = "PASSWORD_RESET";
    public static final String PURPOSE_EMAIL_CHANGE = "EMAIL_CHANGE";
    public static final String PURPOSE_PHONE_CHANGE = "PHONE_CHANGE";

    private static final Set<String> VALID_OTP_PURPOSES = Set.of(
            PURPOSE_REGISTRATION,
            PURPOSE_PASSWORD_RESET,
            PURPOSE_EMAIL_CHANGE,
            PURPOSE_PHONE_CHANGE);

    /* otp_verifications has no separate verified state. */
    private static final Map<String, VerifiedOTP> VERIFIED_OTPS =
            new ConcurrentHashMap<>();

    private static final class VerifiedOTP {
        private final long otpId;
        private final LocalDateTime expiresAt;

        private VerifiedOTP(long otpId, LocalDateTime expiresAt) {
            this.otpId = otpId;
            this.expiresAt = expiresAt;
        }
    }

    // =========================================================
    // PASSWORD RESET
    // =========================================================

    public boolean resetPassword(
            String email,
            String newPassword) {

        if (isBlank(email)) {
            return false;
        }

        if (isBlank(newPassword)) {
            return false;
        }

        String normalizedIdentifier = normalizeIdentifier(email);

        String key = otpKey(
                normalizedIdentifier,
                PURPOSE_PASSWORD_RESET);

        VerifiedOTP verifiedOTP = VERIFIED_OTPS.get(key);

        if (verifiedOTP == null
                || !LocalDateTime.now().isBefore(verifiedOTP.expiresAt)) {

            VERIFIED_OTPS.remove(key);
            return false;
        }

        String hashedPassword = PasswordHasher.hash(newPassword);

        boolean updated = accountDAO.updatePasswordAndConsumeOTP(
                normalizedIdentifier,
                hashedPassword,
                verifiedOTP.otpId,
                normalizedIdentifier,
                PURPOSE_PASSWORD_RESET);

        if (updated) {
            VERIFIED_OTPS.remove(key);
        }

        return updated;
    }

    // =========================================================
    // ACCOUNT EXISTS
    // =========================================================

    public boolean accountExists(
            String identifier) {

        if (isBlank(identifier)) {
            return false;
        }

        return accountDAO.accountExists(
                identifier.trim());
    }

    // =========================================================
    // SEND OTP
    // =========================================================

    /**
     * Existing method kept for Forgot Password flow.
     *
     * Purpose = PASSWORD_RESET
     */
    public boolean sendOTP(
            String identifier) {

        return sendOTP(
                identifier,
                PURPOSE_PASSWORD_RESET);
    }

    /**
     * Send OTP according to purpose.
     */
    public synchronized boolean sendOTP(
            String identifier,
            String purpose) {

        if (isBlank(identifier)) {
            return false;
        }

        if (isBlank(purpose)) {
            return false;
        }

        String normalizedIdentifier = normalizeIdentifier(identifier);
        String normalizedPurpose = normalizePurpose(purpose);

        if (normalizedPurpose == null) {
            return false;
        }

        VERIFIED_OTPS.remove(
                otpKey(normalizedIdentifier, normalizedPurpose));

        String recipientEmail = normalizedIdentifier;

        if (!isEmail(recipientEmail)) {
            recipientEmail = accountDAO.getEmailByIdentifier(
                    normalizedIdentifier);
        }

        if (isBlank(recipientEmail)) {
            return false;
        }

        if (PURPOSE_PASSWORD_RESET.equals(normalizedPurpose)
                && !accountDAO.accountExists(normalizedIdentifier)) {
            return false;
        }

        // -----------------------------------------------------
        // Check existing OTP
        // -----------------------------------------------------

        OTPRecord existing = accountDAO.getLatestOTP(
                normalizedIdentifier,
                normalizedPurpose);

        int resendCount = 0;

        if (existing != null) {

            // -------------------------------------------------
            // Already used
            // -------------------------------------------------

            if (existing.isUsed()) {

                accountDAO.deleteOTPRecords(
                        normalizedIdentifier,
                        normalizedPurpose);

                existing = null;
            }
        }

        if (existing != null) {

            // -------------------------------------------------
            // Expired OTP
            // -------------------------------------------------

            if (isExpired(existing)) {

                accountDAO.deleteOTPRecords(
                        normalizedIdentifier,
                        normalizedPurpose);

                existing = null;
            }
        }

        if (existing != null) {

            // -------------------------------------------------
            // Maximum resend
            // -------------------------------------------------

            if (existing.getResendCount() >= MAX_OTP_RESENDS) {

                return false;
            }

            // -------------------------------------------------
            // Resend cooldown
            // -------------------------------------------------

            if (!canResend(existing)) {

                return false;
            }

            resendCount = existing.getResendCount() + 1;
        }

        // -----------------------------------------------------
        // Generate OTP
        // -----------------------------------------------------

        String otp = OTPGenerator.generateOTP();

        LocalDateTime expiresAt = LocalDateTime.now()
                .plusMinutes(
                        OTP_EXPIRY_MINUTES);

        // -----------------------------------------------------
        // Delete previous OTP
        // -----------------------------------------------------

        accountDAO.deleteOTPRecords(
                normalizedIdentifier,
                normalizedPurpose);

        // -----------------------------------------------------
        // Save OTP in database
        // -----------------------------------------------------

        boolean saved = accountDAO.createOTP(
                normalizedIdentifier,
                otp,
                normalizedPurpose,
                expiresAt,
                resendCount);

        if (!saved) {
            return false;
        }

        // -----------------------------------------------------
        // Send Email
        // -----------------------------------------------------

        boolean sent = EmailSender.sendOTP(
                recipientEmail,
                otp,
                normalizedPurpose);

        if (!sent) {
            // Keep the row so cooldown and resend limits still apply even
            // when the mail provider rejects delivery.
            return false;
        }

        return true;
    }

    // =========================================================
    // SEND REGISTRATION OTP
    // =========================================================

    public boolean sendRegistrationOTP(
            String email) {

        return sendOTP(
                email,
                PURPOSE_REGISTRATION);
    }

    // =========================================================
    // VERIFY OTP
    // =========================================================

    /**
     * Existing method kept for Forgot Password.
     *
     * Purpose = PASSWORD_RESET
     */
    public boolean verifyOTP(
            String identifier,
            String otp) {

        return verifyOTP(
                identifier,
                otp,
                PURPOSE_PASSWORD_RESET);
    }

    /**
     * Verify OTP according to purpose.
     */
    public synchronized boolean verifyOTP(
            String identifier,
            String otp,
            String purpose) {

        if (isBlank(identifier)
                || isBlank(otp)
                || isBlank(purpose)) {

            return false;
        }

        String normalizedIdentifier = normalizeIdentifier(identifier);
        String normalizedPurpose = normalizePurpose(purpose);

        if (normalizedPurpose == null) {
            return false;
        }

        String verificationKey = otpKey(
                normalizedIdentifier,
                normalizedPurpose);

        if (VERIFIED_OTPS.containsKey(verificationKey)) {
            return false;
        }

        String enteredOTP = otp.trim();

        OTPRecord record = accountDAO.getLatestOTP(
                normalizedIdentifier,
                normalizedPurpose);

        // -----------------------------------------------------
        // OTP not found
        // -----------------------------------------------------

        if (record == null) {
            return false;
        }

        if (!normalizedIdentifier.equals(record.getIdentifier())) {
            return false;
        }

        // -----------------------------------------------------
        // Already used
        // -----------------------------------------------------

        if (record.isUsed()) {

            accountDAO.deleteOTPRecords(
                    normalizedIdentifier,
                    normalizedPurpose);

            return false;
        }

        // -----------------------------------------------------
        // Expired
        // -----------------------------------------------------

        if (isExpired(record)) {

            accountDAO.deleteOTPRecords(
                    normalizedIdentifier,
                    normalizedPurpose);

            return false;
        }

        // -----------------------------------------------------
        // Attempt limit
        // -----------------------------------------------------

        if (record.getAttemptCount() >= MAX_OTP_ATTEMPTS) {

            return false;
        }

        // -----------------------------------------------------
        // Wrong OTP
        // -----------------------------------------------------

        if (!record.getOtpCode()
                .equals(enteredOTP)) {

            accountDAO.incrementOTPAttempt(
                    record.getId(),
                    normalizedIdentifier,
                    normalizedPurpose,
                    MAX_OTP_ATTEMPTS);

            return false;
        }

        // -----------------------------------------------------
        // Correct OTP
        // -----------------------------------------------------

        synchronized (VERIFIED_OTPS) {
            if (VERIFIED_OTPS.containsKey(verificationKey)) {
                return false;
            }

            VERIFIED_OTPS.put(
                    verificationKey,
                    new VerifiedOTP(
                            record.getId(),
                            record.getExpiresAt()));
        }

        return true;
    }

    // =========================================================
    // VERIFY REGISTRATION OTP
    // =========================================================

    /**
     * Verifies registration OTP only.
     *
     * Does NOT create account here.
     *
     * Account creation is handled separately by
     * completeRegistration().
     */
    public boolean verifyRegistrationOTP(
            String email,
            String otp) {

        return verifyOTP(
                email,
                otp,
                PURPOSE_REGISTRATION);
    }

    // =========================================================
    // COMPLETE REGISTRATION
    // =========================================================

    /**
     * Creates the actual account after OTP verification.
     *
     * Flow:
     *
     * pending_registrations
     * ↓
     * account
     * +
     * user_info
     * ↓
     * pending registration deleted
     */
    public boolean completeRegistration(
            String email) {

        if (isBlank(email)) {
            return false;
        }

        String normalizedEmail = normalizeEmail(email);

        if (!hasVerifiedOTP(
                normalizedEmail,
                PURPOSE_REGISTRATION)) {
            return false;
        }

        // -----------------------------------------------------
        // Get pending registration
        // -----------------------------------------------------

        User pendingUser = accountDAO.getPendingRegistration(
                normalizedEmail);

        if (pendingUser == null) {

            return false;
        }

        // -----------------------------------------------------
        // Final duplicate check
        // -----------------------------------------------------

        if (accountDAO.usernameExists(
                pendingUser.getUsername())) {

            return false;
        }

        if (accountDAO.emailExists(
                pendingUser.getEmail())) {

            return false;
        }

        if (accountDAO.phoneExists(
                pendingUser.getPhone())) {

            return false;
        }

        // -----------------------------------------------------
        // Create verified account
        // -----------------------------------------------------

        boolean created = accountDAO.createVerifiedUser(
                pendingUser);

        if (!created) {

            return false;
        }

        // -----------------------------------------------------
        // Delete pending registration
        // -----------------------------------------------------

        accountDAO.deletePendingRegistrationByEmail(
                normalizedEmail);

        // -----------------------------------------------------
        // Delete registration OTP record
        // -----------------------------------------------------

        accountDAO.deleteOTPRecords(
                normalizedEmail,
                PURPOSE_REGISTRATION);

        VERIFIED_OTPS.remove(
                otpKey(normalizedEmail, PURPOSE_REGISTRATION));

        return true;
    }

    // =========================================================
    // COMPLETE PENDING USER REGISTRATION
    // =========================================================

    /**
     * Creates the real account after successful OTP verification.
     *
     * Flow:
     * pending_registrations
     * ↓
     * account + user_info
     * ↓
     * delete pending registration
     */
    public boolean completePendingRegistration(String email) {
        return completeRegistration(email);
    }

    // =========================================================
    // REGISTER USER
    // =========================================================

    /**
     * Starts passenger registration.
     *
     * IMPORTANT:
     * This method DOES NOT create an account.
     *
     * It:
     *
     * 1. validates user
     * 2. checks duplicates
     * 3. hashes password
     * 4. saves pending registration
     * 5. sends registration OTP
     *
     * Account is created only after OTP verification.
     */
    // =========================================================
    // START USER REGISTRATION
    // =========================================================

    public boolean startUserRegistration(User user) {

        if (user == null) {
            return false;
        }

        validateUserData(user);

        String email = user.getEmail()
                .trim()
                .toLowerCase();

        user.setEmail(email);

        // -----------------------------------------------------
        // Check existing account
        // -----------------------------------------------------

        if (accountDAO.usernameExists(user.getUsername())) {
            throw new IllegalArgumentException(
                    "Username already exists.");
        }

        if (accountDAO.emailExists(email)) {
            throw new IllegalArgumentException(
                    "Email already exists.");
        }

        if (accountDAO.phoneExists(user.getPhone())) {
            throw new IllegalArgumentException(
                    "Phone number already exists.");
        }

        // -----------------------------------------------------
        // Hash password
        // -----------------------------------------------------

        String hashedPassword = PasswordHasher.hash(
                user.getPassword());

        user.setRole("USER");

        // -----------------------------------------------------
        // Pending registration expiry
        // -----------------------------------------------------

        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);

        // -----------------------------------------------------
        // Save pending registration
        // -----------------------------------------------------

        boolean saved = accountDAO.insertPendingRegistration(
                user,
                hashedPassword,
                expiresAt);

        if (!saved) {
            return false;
        }

        // -----------------------------------------------------
        // Send registration OTP
        // -----------------------------------------------------

        boolean otpSent = sendOTP(
                email,
                PURPOSE_REGISTRATION);

        if (!otpSent) {

            accountDAO.deletePendingRegistrationByEmail(
                    email);

            return false;
        }

        return true;
    }

    public boolean registerUser(
            User user) {

        if (user == null) {

            throw new IllegalArgumentException(
                    "User information is required.");
        }

        normalizeUser(user);

        validateUserData(user);

        // -----------------------------------------------------
        // Duplicate username
        // -----------------------------------------------------

        if (accountDAO.usernameExists(
                user.getUsername())) {

            throw new IllegalArgumentException(
                    "Username already exists.");
        }

        // -----------------------------------------------------
        // Duplicate email
        // -----------------------------------------------------

        if (accountDAO.emailExists(
                user.getEmail())) {

            throw new IllegalArgumentException(
                    "Email already exists.");
        }

        // -----------------------------------------------------
        // Duplicate phone
        // -----------------------------------------------------

        if (accountDAO.phoneExists(
                user.getPhone())) {

            throw new IllegalArgumentException(
                    "Phone number already exists.");
        }

        // -----------------------------------------------------
        // Hash password
        // -----------------------------------------------------

        String hashedPassword = PasswordHasher.hash(
                user.getPassword());

        user.setRole("USER");

        // -----------------------------------------------------
        // Pending registration expiry
        // -----------------------------------------------------

        LocalDateTime registrationExpiresAt = LocalDateTime.now()
                .plusMinutes(
                        OTP_EXPIRY_MINUTES);

        // -----------------------------------------------------
        // Save pending registration
        // -----------------------------------------------------

        boolean pendingSaved = accountDAO.insertPendingRegistration(
                user,
                hashedPassword,
                registrationExpiresAt);

        if (!pendingSaved) {

            throw new RuntimeException(
                    "Unable to start registration.");
        }

        // -----------------------------------------------------
        // Send registration OTP
        // -----------------------------------------------------

        boolean otpSent = sendRegistrationOTP(
                user.getEmail());

        if (!otpSent) {

            accountDAO.deletePendingRegistrationByEmail(
                    user.getEmail());

            throw new RuntimeException(
                    "Unable to send OTP. "
                            + "Please check your email and try again.");
        }

        return true;
    }

    // =========================================================
    // DRIVER REGISTRATION
    // =========================================================

    /**
     * Driver registration remains direct for now.
     *
     * We will apply the same OTP verification flow to
     * Driver registration after passenger flow is completed.
     */
    public void registerDriver(
            Driver driver) {

        if (driver == null) {

            throw new IllegalArgumentException(
                    "Driver information is required.");
        }

        validateDriverData(driver);

        normalizeDriver(driver);

        // -----------------------------------------------------
        // Duplicate username
        // -----------------------------------------------------

        if (accountDAO.usernameExists(
                driver.getUsername())) {

            throw new IllegalArgumentException(
                    "Username already exists.");
        }

        // -----------------------------------------------------
        // Duplicate email
        // -----------------------------------------------------

        if (accountDAO.emailExists(
                driver.getEmail())) {

            throw new IllegalArgumentException(
                    "Email already exists.");
        }

        // -----------------------------------------------------
        // Duplicate phone
        // -----------------------------------------------------

        if (accountDAO.phoneExists(
                driver.getPhone())) {

            throw new IllegalArgumentException(
                    "Phone number already exists.");
        }

        // -----------------------------------------------------
        // Password hash
        // -----------------------------------------------------

        driver.setPassword(
                PasswordHasher.hash(
                        driver.getPassword()));

        driver.setRole("DRIVER");

        // -----------------------------------------------------
        // Insert driver
        // -----------------------------------------------------

        if (!accountDAO.insertDriver(
                driver)) {

            throw new RuntimeException(
                    "Unable to register driver.");
        }
    }

    // =========================================================
    // LOGIN
    // =========================================================

    public User login(
            String usernameOrEmail,
            String password) {

        if (isBlank(usernameOrEmail)
                || isBlank(password)) {

            return null;
        }

        String identifier = usernameOrEmail.trim();

        User user = accountDAO.getUserByUsernameOrEmail(
                identifier);

        if (user == null) {
            return null;
        }

        // -----------------------------------------------------
        // Password check
        // -----------------------------------------------------

        if (!PasswordHasher.verify(
                password,
                user.getPassword())) {

            return null;
        }

        // -----------------------------------------------------
        // Account status
        // -----------------------------------------------------

        String status = user.getStatus();

        if (status == null) {
            return null;
        }

        if (!status.equalsIgnoreCase(
                "ACTIVE")) {

            return null;
        }

        String role = user.getRole();

        if (isBlank(role)) {
            return null;
        }

        role = role.trim().toUpperCase(Locale.ROOT);

        if (!VALID_ACCOUNT_ROLES.contains(role)) {
            return null;
        }

        user.setRole(role);

        if ("ADMIN".equals(role)) {
            user.setPermissionJson(
                    accountDAO.getAdminPermission(user.getId()));
        }

        return user;
    }

    // =========================================================
    // OTP REMAINING TIME
    // =========================================================

    /**
     * Returns remaining OTP seconds.
     *
     * Returns 0 if no OTP exists or expired.
     */
    public long getOTPRemainingSeconds(
            String identifier,
            String purpose) {

        if (isBlank(identifier)
                || isBlank(purpose)) {

            return 0;
        }

        String normalizedIdentifier = normalizeIdentifier(identifier);

        OTPRecord record = accountDAO.getLatestOTP(
                normalizedIdentifier,
                purpose);

        if (record == null) {
            return 0;
        }

        if (record.isUsed()) {
            return 0;
        }

        if (isExpired(record)) {
            return 0;
        }

        long seconds = Duration.between(
                LocalDateTime.now(),
                record.getExpiresAt())
                .getSeconds();

        return Math.max(
                seconds,
                0);
    }

    // =========================================================
    // RESEND CHECK
    // =========================================================

    public boolean canResendOTP(
            String identifier,
            String purpose) {

        if (isBlank(identifier)
                || isBlank(purpose)) {

            return false;
        }

        String normalizedIdentifier = normalizeIdentifier(identifier);
        String normalizedPurpose = normalizePurpose(purpose);

        if (normalizedPurpose == null) {
            return false;
        }

        OTPRecord record = accountDAO.getLatestOTP(
                normalizedIdentifier,
                normalizedPurpose);

        // No OTP = can send
        if (record == null) {
            return true;
        }

        // Expired = new OTP cycle
        if (isExpired(record)) {
            return true;
        }

        // Used = no resend
        if (record.isUsed()) {
            return false;
        }

        // Maximum resend reached
        if (record.getResendCount() >= MAX_OTP_RESENDS) {

            return false;
        }

        return canResend(record);
    }

    // =========================================================
    // RESEND REMAINING SECONDS
    // =========================================================

    public long getResendRemainingSeconds(
            String identifier,
            String purpose) {

        if (isBlank(identifier)
                || isBlank(purpose)) {

            return 0;
        }

        String normalizedIdentifier = normalizeIdentifier(identifier);
        String normalizedPurpose = normalizePurpose(purpose);

        if (normalizedPurpose == null) {
            return 0;
        }

        OTPRecord record = accountDAO.getLatestOTP(
                normalizedIdentifier,
                normalizedPurpose);

        if (record == null) {
            return 0;
        }

        if (record.getLastSentAt() == null) {
            return 0;
        }

        long elapsed = Duration.between(
                record.getLastSentAt(),
                LocalDateTime.now())
                .getSeconds();

        long remaining = OTP_RESEND_COOLDOWN_SECONDS
                - elapsed;

        return Math.max(
                remaining,
                0);
    }

    // =========================================================
    // CLEAR OTP
    // =========================================================

    public void clearOTP(
            String identifier,
            String purpose) {

        if (isBlank(identifier)
                || isBlank(purpose)) {

            return;
        }

        String normalizedPurpose = normalizePurpose(purpose);

        if (normalizedPurpose == null) {
            return;
        }

        accountDAO.deleteOTPRecords(
                normalizeIdentifier(identifier),
                normalizedPurpose);
    }

    // =========================================================
    // CHECK OTP EXPIRY
    // =========================================================

    private boolean isExpired(
            OTPRecord record) {

        if (record == null) {
            return true;
        }

        if (record.getExpiresAt() == null) {
            return true;
        }

        return !LocalDateTime.now()
                .isBefore(
                        record.getExpiresAt());
    }

    // =========================================================
    // CHECK RESEND COOLDOWN
    // =========================================================

    private boolean canResend(
            OTPRecord record) {

        if (record == null) {
            return true;
        }

        if (record.getLastSentAt() == null) {
            return true;
        }

        long elapsed = Duration.between(
                record.getLastSentAt(),
                LocalDateTime.now())
                .getSeconds();

        return elapsed >= OTP_RESEND_COOLDOWN_SECONDS;
    }

    private boolean hasVerifiedOTP(
            String identifier,
            String purpose) {

        String key = otpKey(identifier, purpose);
        VerifiedOTP verifiedOTP = VERIFIED_OTPS.get(key);

        if (verifiedOTP == null) {
            return false;
        }

        if (!LocalDateTime.now().isBefore(verifiedOTP.expiresAt)) {
            VERIFIED_OTPS.remove(key);
            return false;
        }

        OTPRecord record = accountDAO.getLatestOTP(
                normalizeIdentifier(identifier),
                normalizePurpose(purpose));

        if (record == null
                || record.getId() != verifiedOTP.otpId
                || record.isUsed()
                || isExpired(record)) {
            VERIFIED_OTPS.remove(key);
            return false;
        }

        return true;
    }

    private String otpKey(
            String identifier,
            String purpose) {

        return purpose + "\u0000" + identifier;
    }

    private String normalizePurpose(
            String purpose) {

        if (purpose == null) {
            return null;
        }

        String normalizedPurpose = purpose.trim()
                .toUpperCase(Locale.ROOT);

        return VALID_OTP_PURPOSES.contains(normalizedPurpose)
                ? normalizedPurpose
                : null;
    }

    private boolean isEmail(
            String value) {

        return value != null
                && value.matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    // =========================================================
    // NORMALIZE USER
    // =========================================================

    private void normalizeUser(
            User user) {

        if (user.getFullName() != null) {
            user.setFullName(
                    user.getFullName().trim());
        }

        if (user.getUsername() != null) {
            user.setUsername(
                    user.getUsername()
                            .trim()
                            .toLowerCase(
                                    Locale.ROOT));
        }

        if (user.getEmail() != null) {
            user.setEmail(
                    normalizeEmail(
                            user.getEmail()));
        }

        if (user.getPhone() != null) {
            user.setPhone(
                    user.getPhone().trim());
        }

        if (user.getAddress() != null) {
            user.setAddress(
                    user.getAddress().trim());
        }
    }

    // =========================================================
    // NORMALIZE DRIVER
    // =========================================================

    private void normalizeDriver(
            Driver driver) {

        if (driver.getFullName() != null) {
            driver.setFullName(
                    driver.getFullName().trim());
        }

        if (driver.getUsername() != null) {
            driver.setUsername(
                    driver.getUsername()
                            .trim()
                            .toLowerCase(
                                    Locale.ROOT));
        }

        if (driver.getEmail() != null) {
            driver.setEmail(
                    normalizeEmail(
                            driver.getEmail()));
        }

        if (driver.getPhone() != null) {
            driver.setPhone(
                    driver.getPhone().trim());
        }

        if (driver.getAddress() != null) {
            driver.setAddress(
                    driver.getAddress().trim());
        }
    }

    // =========================================================
    // NORMALIZE EMAIL
    // =========================================================

    private String normalizeEmail(
            String email) {

        if (email == null) {
            return null;
        }

        return email.trim()
                .toLowerCase(
                        Locale.ROOT);
    }

    // =========================================================
    // NORMALIZE IDENTIFIER
    // =========================================================

    private String normalizeIdentifier(
            String identifier) {

        if (identifier == null) {
            return null;
        }

        return identifier.trim()
                .toLowerCase(
                        Locale.ROOT);
    }

    // =========================================================
    // USER VALIDATION
    // =========================================================

    private void validateUserData(
            User user) {

        if (isBlank(user.getFullName())) {

            throw new IllegalArgumentException(
                    "Full name is required.");
        }

        if (isBlank(user.getUsername())) {

            throw new IllegalArgumentException(
                    "Username is required.");
        }

        if (!user.getUsername()
                .matches("^[a-z0-9_]{3,30}$")) {

            throw new IllegalArgumentException(
                    "Username must contain only lowercase "
                            + "letters, numbers and underscore.");
        }

        if (isBlank(user.getEmail())) {

            throw new IllegalArgumentException(
                    "Email is required.");
        }

        if (!user.getEmail()
                .matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address.");
        }

        if (isBlank(user.getPhone())) {

            throw new IllegalArgumentException(
                    "Phone number is required.");
        }

        if (!user.getPhone()
                .matches("^01\\d{9}$")) {

            throw new IllegalArgumentException(
                    "Enter a valid 11-digit "
                            + "Bangladeshi phone number.");
        }

        if (isBlank(user.getAddress())) {

            throw new IllegalArgumentException(
                    "Address is required.");
        }

        if (isBlank(user.getPassword())) {

            throw new IllegalArgumentException(
                    "Password is required.");
        }

        if (user.getPassword().length() < 8) {

            throw new IllegalArgumentException(
                    "Password must be at least 8 characters.");
        }
    }

    // =========================================================
    // DRIVER VALIDATION
    // =========================================================

    private void validateDriverData(
            Driver driver) {

        if (isBlank(driver.getUsername())) {

            throw new IllegalArgumentException(
                    "Username is required.");
        }

        if (isBlank(driver.getEmail())) {

            throw new IllegalArgumentException(
                    "Email is required.");
        }

        if (isBlank(driver.getPhone())) {

            throw new IllegalArgumentException(
                    "Phone number is required.");
        }

        if (isBlank(driver.getPassword())) {

            throw new IllegalArgumentException(
                    "Password is required.");
        }

        if (driver.getPassword().length() < 8) {

            throw new IllegalArgumentException(
                    "Password must be at least 8 characters.");
        }
    }

    // =========================================================
    // BLANK CHECK
    // =========================================================

    private boolean isBlank(
            String value) {

        return value == null
                || value.trim().isEmpty();
    }
}

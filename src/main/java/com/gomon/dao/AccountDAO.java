package com.gomon.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import com.gomon.database.DatabaseConnection;
import com.gomon.model.Driver;
import com.gomon.model.User;
import com.gomon.utils.PasswordHasher;

public class AccountDAO {

    // =========================================================
    // PASSWORD
    // =========================================================

    public boolean updatePassword(String email, String password) {

        String sql = """
                UPDATE account
                SET password = ?
                WHERE email = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, password);
            ps.setString(2, email);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // ACCOUNT EXISTS
    // =========================================================

    public boolean accountExists(String identifier) {

        String sql = """
                SELECT id
                FROM account
                WHERE email = ?
                   OR phone = ?
                   OR username = ?
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identifier);
            ps.setString(2, identifier);
            ps.setString(3, identifier);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Resolves the delivery email for an email, phone, or username
     * identifier without exposing any password data.
     */
    public String getEmailByIdentifier(String identifier) {

        String sql = """
                SELECT email
                FROM account
                WHERE email = ?
                   OR phone = ?
                   OR username = ?
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identifier);
            ps.setString(2, identifier);
            ps.setString(3, identifier);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("email") : null;
            }

        } catch (SQLException e) {
            System.err.println("Unable to resolve account email.");
            return null;
        }
    }

    /**
     * Updates the password and consumes the verified OTP in one transaction.
     * The OTP row is not marked used until the account update succeeds.
     */
    public boolean updatePasswordAndConsumeOTP(
            String identifier,
            String hashedPassword,
            long otpId,
            String otpIdentifier,
            String purpose) {

        String passwordSql = """
                UPDATE account
                SET password = ?
                WHERE email = ?
                   OR phone = ?
                   OR username = ?
                """;

        String consumeOtpSql = """
                UPDATE otp_verifications
                SET is_used = 1
                WHERE id = ?
                  AND identifier = ?
                  AND purpose = ?
                  AND is_used = 0
                  AND expires_at > CURRENT_TIMESTAMP
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            boolean originalAutoCommit = con.getAutoCommit();

            try {
                con.setAutoCommit(false);

                int accountRows;
                try (PreparedStatement ps = con.prepareStatement(passwordSql)) {
                    ps.setString(1, hashedPassword);
                    ps.setString(2, identifier);
                    ps.setString(3, identifier);
                    ps.setString(4, identifier);
                    accountRows = ps.executeUpdate();
                }

                if (accountRows != 1) {
                    con.rollback();
                    return false;
                }

                int otpRows;
                try (PreparedStatement ps = con.prepareStatement(consumeOtpSql)) {
                    ps.setLong(1, otpId);
                    ps.setString(2, otpIdentifier);
                    ps.setString(3, purpose);
                    otpRows = ps.executeUpdate();
                }

                if (otpRows != 1) {
                    con.rollback();
                    return false;
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException ignored) {
                }
                System.err.println("Unable to complete password reset transaction.");
                return false;

            } finally {
                try {
                    con.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }

        } catch (SQLException e) {
            System.err.println("Unable to complete password reset transaction.");
            return false;
        }
    }

    // =========================================================
    // GET USER BY USERNAME / EMAIL
    // =========================================================

    public User getUserByUsernameOrEmail(String usernameOrEmail) {

        String sql = """
                SELECT *
                FROM account
                WHERE username = ?
                   OR email = ?
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usernameOrEmail);
            ps.setString(2, usernameOrEmail);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUser(rs);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // =========================================================
    // GET USER BY ID
    // =========================================================

    public User getUserById(int id) {

        String sql = """
                SELECT *
                FROM account
                WHERE id = ?
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUser(rs);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public String getAdminPermission(int accountId) {
        String sql = "SELECT permission FROM admin_info WHERE account_id=? LIMIT 1";
        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("permission") : null;
            }
        } catch (Exception e) {
            System.err.println("Unable to load admin permissions.");
            return null;
        }
    }

    // =========================================================
    // USERNAME EXISTS
    // =========================================================

    public boolean usernameExists(String username) {

        String sql = """
                SELECT id
                FROM account
                WHERE username = ?
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // EMAIL EXISTS
    // =========================================================

    public boolean emailExists(String email) {

        String sql = """
                SELECT id
                FROM account
                WHERE email = ?
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // PHONE EXISTS
    // =========================================================

    public boolean phoneExists(String phone) {

        String sql = """
                SELECT id
                FROM account
                WHERE phone = ?
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // PENDING REGISTRATION
    // =========================================================

    /**
     * Saves registration data temporarily.
     *
     * Account will NOT be created here.
     * Account will be created only after OTP verification.
     */
    public boolean insertPendingRegistration(
            User user,
            String hashedPassword,
            LocalDateTime expiresAt) {

        // Remove old pending registration first.
        deletePendingRegistrationByEmail(user.getEmail());

        String sql = """
                INSERT INTO pending_registrations
                (
                    full_name,
                    username,
                    email,
                    phone,
                    address,
                    password,
                    role,
                    expires_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getAddress());
            ps.setString(6, hashedPassword);
            ps.setString(7, "USER");
            ps.setTimestamp(
                    8,
                    Timestamp.valueOf(expiresAt));

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();

            System.err.println("=================================");
            System.err.println("PENDING REGISTRATION ERROR");
            System.err.println("Message   : " + e.getMessage());
            System.err.println("Cause     : " + e.getCause());

            if (e instanceof java.sql.SQLException sqlEx) {
                System.err.println("SQL State : " + sqlEx.getSQLState());
                System.err.println("Error Code: " + sqlEx.getErrorCode());
            }

            System.err.println("=================================");

            throw new RuntimeException(
                    "Unable to save pending registration.",
                    e);
        }
    }

    // =========================================================
    // FIND PENDING REGISTRATION
    // =========================================================

    public User getPendingRegistration(String email) {

        String sql = """
                SELECT *
                FROM pending_registrations
                WHERE email = ?
                  AND expires_at > NOW()
                ORDER BY id DESC
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    User user = new User();

                    user.setId(rs.getInt("id"));
                    user.setFullName(
                            rs.getString("full_name"));
                    user.setUsername(
                            rs.getString("username"));
                    user.setEmail(
                            rs.getString("email"));
                    user.setPhone(
                            rs.getString("phone"));
                    user.setAddress(
                            rs.getString("address"));
                    user.setPassword(
                            rs.getString("password"));
                    user.setRole(
                            rs.getString("role"));

                    return user;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // =========================================================
    // DELETE PENDING REGISTRATION
    // =========================================================

    public boolean deletePendingRegistrationByEmail(
            String email) {

        String sql = """
                DELETE FROM pending_registrations
                WHERE email = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // DELETE EXPIRED PENDING REGISTRATIONS
    // =========================================================

    public void deleteExpiredPendingRegistrations() {

        String sql = """
                DELETE FROM pending_registrations
                WHERE expires_at <= NOW()
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================================
    // OTP
    // =========================================================

    /**
     * Creates a new OTP record.
     */
    public boolean createOTP(
            String identifier,
            String otp,
            String purpose,
            LocalDateTime expiresAt,
            int resendCount) {

        String sql = """
                INSERT INTO otp_verifications
                (
                    identifier,
                    otp_code,
                    purpose,
                    expires_at,
                    is_used,
                    attempt_count,
                    resend_count,
                    last_sent_at
                )
                VALUES (?, ?, ?, ?, 0, 0, ?, NOW())
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identifier);
            ps.setString(2, otp);
            ps.setString(3, purpose);
            ps.setTimestamp(
                    4,
                    Timestamp.valueOf(expiresAt));
            ps.setInt(5, resendCount);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException(
                    "Unable to create OTP.",
                    e);
        }
    }

    // =========================================================
    // GET OTP INFORMATION
    // =========================================================

    public OTPRecord getLatestOTP(
            String identifier,
            String purpose) {

        String sql = """
                SELECT
                    id,
                    identifier,
                    otp_code,
                    expires_at,
                    is_used,
                    attempt_count,
                    resend_count,
                    last_sent_at
                FROM otp_verifications
                WHERE identifier = ?
                  AND purpose = ?
                ORDER BY id DESC
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identifier);
            ps.setString(2, purpose);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new OTPRecord(
                            rs.getLong("id"),
                            rs.getString("identifier"),
                            rs.getString("otp_code"),
                            rs.getTimestamp("expires_at")
                                    .toLocalDateTime(),
                            rs.getBoolean("is_used"),
                            rs.getInt("attempt_count"),
                            rs.getInt("resend_count"),
                            rs.getTimestamp("last_sent_at") == null
                                    ? null
                                    : rs.getTimestamp("last_sent_at")
                                            .toLocalDateTime());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // =========================================================
    // INCREMENT OTP ATTEMPT
    // =========================================================

    public boolean incrementOTPAttempt(long otpId) {

        String sql = """
                UPDATE otp_verifications
                SET attempt_count = attempt_count + 1
                WHERE id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, otpId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean incrementOTPAttempt(
            long otpId,
            String identifier,
            String purpose,
            int maximumAttempts) {

        String sql = """
                UPDATE otp_verifications
                SET attempt_count = attempt_count + 1
                WHERE id = ?
                  AND identifier = ?
                  AND purpose = ?
                  AND is_used = 0
                  AND attempt_count < ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, otpId);
            ps.setString(2, identifier);
            ps.setString(3, purpose);
            ps.setInt(4, maximumAttempts);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Unable to record OTP attempt.");
            return false;
        }
    }

    // =========================================================
    // MARK OTP USED
    // =========================================================

    public boolean markOTPUsed(long otpId) {

        String sql = """
                UPDATE otp_verifications
                SET is_used = 1
                WHERE id = ?
                  AND is_used = 0
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, otpId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // DELETE OLD OTP
    // =========================================================

    public void deleteOTPRecords(
            String identifier,
            String purpose) {

        String sql = """
                DELETE FROM otp_verifications
                WHERE identifier = ?
                  AND purpose = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identifier);
            ps.setString(2, purpose);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================================
    // CREATE USER AFTER OTP VERIFICATION
    // =========================================================

    /**
     * Creates account + user_info in ONE transaction.
     *
     * This method must only be called after successful OTP verification.
     */
    public boolean createVerifiedUser(
            User user) {

        String accountSql = """
                INSERT INTO account
                (
                    full_name,
                    username,
                    email,
                    phone,
                    address,
                    password,
                    role,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        String userInfoSql = """
                INSERT INTO user_info
                (
                    account_id
                )
                VALUES (?)
                """;

        Connection con = null;

        try {

            con = DatabaseConnection.getConnection();

            con.setAutoCommit(false);

            // -----------------------------------------------------
            // Account
            // -----------------------------------------------------

            int accountId;

            try (PreparedStatement ps = con.prepareStatement(
                    accountSql,
                    Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, user.getFullName());
                ps.setString(2, user.getUsername());
                ps.setString(3, user.getEmail());
                ps.setString(4, user.getPhone());
                ps.setString(5, user.getAddress());
                ps.setString(6, user.getPassword());
                ps.setString(7, "USER");
                ps.setString(8, "ACTIVE");

                int affected = ps.executeUpdate();

                if (affected == 0) {
                    con.rollback();
                    return false;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }

                    accountId = rs.getInt(1);
                }
            }

            // -----------------------------------------------------
            // User Info
            // -----------------------------------------------------

            try (PreparedStatement ps = con.prepareStatement(
                    userInfoSql)) {

                ps.setInt(1, accountId);

                if (ps.executeUpdate() == 0) {

                    con.rollback();

                    return false;
                }
            }

            con.commit();

            user.setId(accountId);
            user.setRole("USER");
            user.setStatus("ACTIVE");

            return true;

        } catch (Exception e) {

            if (con != null) {

                try {
                    con.rollback();
                } catch (Exception rollbackException) {
                    rollbackException.printStackTrace();
                }
            }

            e.printStackTrace();

            throw new RuntimeException(
                    "Unable to create verified user account.",
                    e);

        } finally {

            if (con != null) {

                try {

                    con.setAutoCommit(true);
                    con.close();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // =========================================================
    // OLD DIRECT USER INSERT
    // =========================================================

    /**
     * Kept for backward compatibility.
     *
     * New registration flow should NOT use this method.
     * Use createVerifiedUser() after OTP verification.
     */
    public boolean insertUser(User user) {

        String sql = """
                INSERT INTO account
                (
                    full_name,
                    username,
                    email,
                    phone,
                    address,
                    password,
                    role,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getAddress());
            ps.setString(6, user.getPassword());
            ps.setString(7, user.getRole());
            ps.setString(8, "ACTIVE");

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }

    // =========================================================
    // DRIVER INSERT
    // =========================================================

    public boolean insertDriver(Driver driver) {

        String accountSql = """
                INSERT INTO account
                (
                    full_name,
                    username,
                    email,
                    phone,
                    address,
                    password,
                    role,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        String driverSql = """
                INSERT INTO driver_info
                (
                    account_id,
                    nid,
                    driving_license,
                    vehicle_type,
                    vehicle_number,
                    work_time
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        Connection con = null;

        try {

            con = DatabaseConnection.getConnection();

            con.setAutoCommit(false);

            int accountId;

            // -----------------------------------------------------
            // Account
            // -----------------------------------------------------

            try (PreparedStatement ps1 = con.prepareStatement(
                    accountSql,
                    Statement.RETURN_GENERATED_KEYS)) {

                ps1.setString(1, driver.getFullName());
                ps1.setString(2, driver.getUsername());
                ps1.setString(3, driver.getEmail());
                ps1.setString(4, driver.getPhone());
                ps1.setString(5, driver.getAddress());
                ps1.setString(6, driver.getPassword());
                ps1.setString(7, "DRIVER");
                ps1.setString(8, "ACTIVE");

                ps1.executeUpdate();

                try (ResultSet rs = ps1.getGeneratedKeys()) {

                    if (!rs.next()) {

                        con.rollback();

                        return false;
                    }

                    accountId = rs.getInt(1);
                }
            }

            // -----------------------------------------------------
            // Driver Info
            // -----------------------------------------------------

            try (PreparedStatement ps2 = con.prepareStatement(
                    driverSql)) {

                ps2.setInt(1, accountId);
                ps2.setString(2, driver.getNid());
                ps2.setString(3, driver.getDrivingLicense());
                ps2.setString(4, driver.getVehicleType());
                ps2.setString(5, driver.getVehicleNumber());
                ps2.setString(6, driver.getWorkTime());

                if (ps2.executeUpdate() == 0) {

                    con.rollback();

                    return false;
                }
            }

            con.commit();

            driver.setId(accountId);
            driver.setRole("DRIVER");
            driver.setStatus("ACTIVE");

            return true;

        } catch (Exception e) {

            if (con != null) {

                try {
                    con.rollback();
                } catch (Exception rollbackException) {
                    rollbackException.printStackTrace();
                }
            }

            e.printStackTrace();

        } finally {

            if (con != null) {

                try {

                    con.setAutoCommit(true);
                    con.close();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        return false;
    }

    // =========================================================
    // CREATE ADMIN ACCOUNT + ADMIN INFO
    // =========================================================

    /**
     * Creates an ADMIN account and its admin_info row atomically.
     * The account role is always the database enum value ADMIN.
     */
    public int createAdminAccount(
            String fullName,
            String username,
            String email,
            String phone,
            String rawPassword,
            String employeeId,
            String department,
            String adminRole,
            String permissionJson) throws SQLException {

        String accountDuplicateSql = """
                SELECT username, email, phone
                FROM account
                WHERE username=?
                   OR email=?
                   OR phone=?
                LIMIT 1
                """;

        String employeeDuplicateSql = """
                SELECT id
                FROM admin_info
                WHERE employee_id=?
                LIMIT 1
                """;

        String accountSql = """
                INSERT INTO account
                (
                    full_name,
                    username,
                    email,
                    phone,
                    password,
                    role,
                    status
                )
                VALUES (?, ?, ?, ?, ?, 'ADMIN', 'ACTIVE')
                """;

        String adminInfoSql = """
                INSERT INTO admin_info
                (
                    account_id,
                    employee_id,
                    department,
                    admin_role,
                    permission
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        Connection con = null;

        try {
            con = DatabaseConnection.getConnection();

            if (con == null) {
                throw new SQLException("Database connection is unavailable.");
            }

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(
                    accountDuplicateSql)) {

                ps.setString(1, username);
                ps.setString(2, email);
                ps.setString(3, phone);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        if (username.equalsIgnoreCase(rs.getString("username"))) {
                            throw new SQLException("Username already exists.");
                        }
                        if (email.equalsIgnoreCase(rs.getString("email"))) {
                            throw new SQLException("Email already exists.");
                        }
                        if (phone.equals(rs.getString("phone"))) {
                            throw new SQLException("Phone number already exists.");
                        }
                        throw new SQLException("An account already uses these details.");
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    employeeDuplicateSql)) {

                ps.setString(1, employeeId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("Employee ID already exists.");
                    }
                }
            }

            int accountId;

            try (PreparedStatement ps = con.prepareStatement(
                    accountSql,
                    Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, fullName);
                ps.setString(2, username);
                ps.setString(3, email);
                ps.setString(4, phone);
                ps.setString(5, PasswordHasher.hash(rawPassword));

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Unable to create admin account.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Unable to obtain admin account ID.");
                    }
                    accountId = keys.getInt(1);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(adminInfoSql)) {
                ps.setInt(1, accountId);
                ps.setString(2, employeeId);
                ps.setString(3, department);
                ps.setString(4, adminRole);
                ps.setString(5, permissionJson);

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Unable to create admin information.");
                }
            }

            con.commit();
            return accountId;

        } catch (SQLException | RuntimeException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
            }
            throw e;

        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    // =========================================================
    // MAP RESULTSET → USER
    // =========================================================

    private User mapUser(ResultSet rs) throws Exception {

        User user = new User();

        user.setId(
                rs.getInt("id"));

        user.setFullName(
                rs.getString("full_name"));

        user.setUsername(
                rs.getString("username"));

        user.setEmail(
                rs.getString("email"));

        user.setPhone(
                rs.getString("phone"));

        user.setAddress(
                rs.getString("address"));

        user.setPassword(
                rs.getString("password"));

        user.setRole(
                rs.getString("role"));

        user.setStatus(
                rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {

            user.setCreatedAt(
                    rs.getTimestamp("created_at")
                            .toLocalDateTime());
        }

        return user;
    }

    // =========================================================
    // OTP RECORD
    // =========================================================

    public static class OTPRecord {

        private final long id;
        private final String identifier;
        private final String otpCode;
        private final LocalDateTime expiresAt;
        private final boolean used;
        private final int attemptCount;
        private final int resendCount;
        private final LocalDateTime lastSentAt;

        public OTPRecord(
                long id,
                String identifier,
                String otpCode,
                LocalDateTime expiresAt,
                boolean used,
                int attemptCount,
                int resendCount,
                LocalDateTime lastSentAt) {

            this.id = id;
            this.identifier = identifier;
            this.otpCode = otpCode;
            this.expiresAt = expiresAt;
            this.used = used;
            this.attemptCount = attemptCount;
            this.resendCount = resendCount;
            this.lastSentAt = lastSentAt;
        }

        public long getId() {
            return id;
        }

        public String getIdentifier() {
            return identifier;
        }

        public String getOtpCode() {
            return otpCode;
        }

        public LocalDateTime getExpiresAt() {
            return expiresAt;
        }

        public boolean isUsed() {
            return used;
        }

        public int getAttemptCount() {
            return attemptCount;
        }

        public int getResendCount() {
            return resendCount;
        }

        public LocalDateTime getLastSentAt() {
            return lastSentAt;
        }
    }
}

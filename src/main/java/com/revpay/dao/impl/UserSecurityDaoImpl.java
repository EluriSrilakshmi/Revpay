package com.revpay.dao.impl;

import com.revpay.dao.IUserSecurityDao;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.UserSecurity;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.sql.*;

/**
 * DAO implementation for UserSecurity entity.
 */
public class UserSecurityDaoImpl implements IUserSecurityDao {

    private static final String INSERT_SQL = """
            INSERT INTO user_security
            (user_id, password_hash, transaction_pin_hash, security_question, security_answer_hash, two_factor_enabled)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_USER_ID = """
            SELECT user_id, password_hash, transaction_pin_hash, security_question, security_answer_hash,
                   two_factor_enabled, failed_login_attempts, account_locked_until,
                   last_otp_hash, otp_expires_at
            FROM user_security WHERE user_id = ?
            """;

    private static final String UPDATE_PASSWORD = """
            UPDATE user_security SET password_hash = ?, updated_at = SYSTIMESTAMP WHERE user_id = ?
            """;

    private static final String UPDATE_PIN = """
            UPDATE user_security SET transaction_pin_hash = ?, updated_at = SYSTIMESTAMP WHERE user_id = ?
            """;

    private static final String UPDATE_TWO_FACTOR = """
            UPDATE user_security SET two_factor_enabled = ?, updated_at = SYSTIMESTAMP WHERE user_id = ?
            """;

    private static final String UPDATE_FAILED_ATTEMPTS = """
            UPDATE user_security SET failed_login_attempts = ?, updated_at = SYSTIMESTAMP WHERE user_id = ?
            """;

    private static final String UPDATE_ACCOUNT_LOCK = """
            UPDATE user_security SET account_locked_until = ?, updated_at = SYSTIMESTAMP WHERE user_id = ?
            """;

    private static final String UPDATE_OTP = """
            UPDATE user_security SET last_otp_hash = ?, otp_expires_at = ?, updated_at = SYSTIMESTAMP
            WHERE user_id = ?
            """;

    @Override
    public void save(UserSecurity security) {
        LoggerUtil.logDaoOperation("UserSecurityDao", "save", "Saving security for userId: " + security.getUserId());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {

            ps.setLong(1, security.getUserId());
            ps.setString(2, security.getPasswordHash());
            ps.setString(3, security.getTransactionPinHash());
            ps.setString(4, security.getSecurityQuestion());
            ps.setString(5, security.getSecurityAnswerHash());
            ps.setInt(6, security.isTwoFactorEnabled() ? 1 : 0);

            ps.executeUpdate();

            LoggerUtil.logSecurityEvent("SECURITY_CREATED", security.getUserId(), "User security record created");

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserSecurityDao", "save", e);
            throw new DatabaseOperationException("Failed to save user security: " + security.getUserId(), e);
        }
    }

    @Override
    public UserSecurity findByUserId(Long userId) {
        LoggerUtil.logDaoOperation("UserSecurityDao", "findByUserId", "Finding security for userId: " + userId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_USER_ID)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUserSecurity(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserSecurityDao", "findByUserId", e);
            throw new DatabaseOperationException("Failed to find user security: " + userId, e);
        }
        return null;
    }

    @Override
    public void updatePassword(Long userId, String passwordHash) {
        LoggerUtil.logDaoOperation("UserSecurityDao", "updatePassword", "Updating password for userId: " + userId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_PASSWORD)) {

            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            ps.executeUpdate();

            LoggerUtil.logPasswordChange(userId);

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserSecurityDao", "updatePassword", e);
            throw new DatabaseOperationException("Failed to update password: " + userId, e);
        }
    }

    @Override
    public void updateTransactionPin(Long userId, String pinHash) {
        LoggerUtil.logDaoOperation("UserSecurityDao", "updateTransactionPin", "Updating PIN for userId: " + userId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_PIN)) {

            ps.setString(1, pinHash);
            ps.setLong(2, userId);
            ps.executeUpdate();

            LoggerUtil.logSecurityEvent("PIN_CHANGED", userId, "Transaction PIN updated");

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserSecurityDao", "updateTransactionPin", e);
            throw new DatabaseOperationException("Failed to update PIN: " + userId, e);
        }
    }

    @Override
    public void updateTwoFactorStatus(Long userId, boolean enabled) {
        LoggerUtil.logDaoOperation("UserSecurityDao", "updateTwoFactorStatus",
                "Updating 2FA for userId: " + userId + " to: " + enabled);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_TWO_FACTOR)) {

            ps.setInt(1, enabled ? 1 : 0);
            ps.setLong(2, userId);
            ps.executeUpdate();

            LoggerUtil.logSecurityEvent("2FA_CHANGED", userId, "2FA " + (enabled ? "enabled" : "disabled"));

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserSecurityDao", "updateTwoFactorStatus", e);
            throw new DatabaseOperationException("Failed to update 2FA status: " + userId, e);
        }
    }

    @Override
    public void updateFailedLoginAttempts(Long userId, int attempts) {
        LoggerUtil.logDaoOperation("UserSecurityDao", "updateFailedLoginAttempts",
                "Updating failed attempts for userId: " + userId + " to: " + attempts);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_FAILED_ATTEMPTS)) {

            ps.setInt(1, attempts);
            ps.setLong(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserSecurityDao", "updateFailedLoginAttempts", e);
            throw new DatabaseOperationException("Failed to update failed login attempts: " + userId, e);
        }
    }

    @Override
    public void lockAccount(Long userId, Timestamp lockedUntil) {
        LoggerUtil.logDaoOperation("UserSecurityDao", "lockAccount",
                "Locking account for userId: " + userId + " until: " + lockedUntil);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_ACCOUNT_LOCK)) {

            ps.setTimestamp(1, lockedUntil);
            ps.setLong(2, userId);
            ps.executeUpdate();

            LoggerUtil.logAccountLocked(userId, "Too many failed login attempts");

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserSecurityDao", "lockAccount", e);
            throw new DatabaseOperationException("Failed to lock account: " + userId, e);
        }
    }

    @Override
    public void unlockAccount(Long userId) {
        LoggerUtil.logDaoOperation("UserSecurityDao", "unlockAccount", "Unlocking account for userId: " + userId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_ACCOUNT_LOCK)) {

            ps.setNull(1, Types.TIMESTAMP);
            ps.setLong(2, userId);
            ps.executeUpdate();

            // Also reset failed attempts
            updateFailedLoginAttempts(userId, 0);

            LoggerUtil.logAccountUnlocked(userId);

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserSecurityDao", "unlockAccount", e);
            throw new DatabaseOperationException("Failed to unlock account: " + userId, e);
        }
    }

    @Override
    public void updateOtp(Long userId, String otpHash, Timestamp expiresAt) {
        LoggerUtil.logDaoOperation("UserSecurityDao", "updateOtp", "Updating OTP for userId: " + userId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_OTP)) {

            ps.setString(1, otpHash);
            ps.setTimestamp(2, expiresAt);
            ps.setLong(3, userId);
            ps.executeUpdate();

            LoggerUtil.logSecurityEvent("OTP_GENERATED", userId, "New OTP generated");

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserSecurityDao", "updateOtp", e);
            throw new DatabaseOperationException("Failed to update OTP: " + userId, e);
        }
    }

    /**
     * Maps a ResultSet row to a UserSecurity object.
     */
    private UserSecurity mapRowToUserSecurity(ResultSet rs) throws SQLException {
        UserSecurity us = new UserSecurity();
        us.setUserId(rs.getLong("user_id"));
        us.setPasswordHash(rs.getString("password_hash"));
        us.setTransactionPinHash(rs.getString("transaction_pin_hash"));
        us.setSecurityQuestion(rs.getString("security_question"));
        us.setSecurityAnswerHash(rs.getString("security_answer_hash"));
        us.setTwoFactorEnabled(rs.getInt("two_factor_enabled") == 1);
        us.setFailedLoginAttempts(rs.getInt("failed_login_attempts"));

        Timestamp accountLockedUntil = rs.getTimestamp("account_locked_until");
        if (accountLockedUntil != null) {
            us.setAccountLockedUntil(accountLockedUntil.toLocalDateTime());
        }

        us.setLastOtpHash(rs.getString("last_otp_hash"));

        Timestamp otpExpiresAt = rs.getTimestamp("otp_expires_at");
        if (otpExpiresAt != null) {
            us.setOtpExpiresAt(otpExpiresAt.toLocalDateTime());
        }

        return us;
    }
}

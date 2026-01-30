package com.revpay.service.impl;

import com.revpay.dao.IUserSecurityDao;
import com.revpay.dao.impl.UserSecurityDaoImpl;
import com.revpay.exception.AuthenticationException;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.UserSecurity;
import com.revpay.service.IUserSecurityService;
import com.revpay.util.LoggerUtil;
import com.revpay.util.SecurityUtil;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Service implementation for UserSecurity operations.
 * Handles password/PIN hashing, account locking, and OTP.
 */
public class UserSecurityServiceImpl implements IUserSecurityService {

    private final IUserSecurityDao userSecurityDao = new UserSecurityDaoImpl();

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 30;
    private static final int OTP_VALIDITY_MINUTES = 5;

    @Override
    public void createUserSecurity(UserSecurity security) {
        if (security == null) {
            throw new IllegalArgumentException("UserSecurity cannot be null");
        }
        if (security.getUserId() == null) {
            throw new IllegalArgumentException("UserId is required");
        }
        if (security.getPasswordHash() == null || security.getPasswordHash().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        // Hash password before storing
        security.setPasswordHash(SecurityUtil.hash(security.getPasswordHash()));

        // Hash PIN if provided
        if (security.getTransactionPinHash() != null && !security.getTransactionPinHash().isBlank()) {
            security.setTransactionPinHash(SecurityUtil.hash(security.getTransactionPinHash()));
        }

        // Hash security answer if provided
        if (security.getSecurityAnswerHash() != null && !security.getSecurityAnswerHash().isBlank()) {
            security.setSecurityAnswerHash(SecurityUtil.hash(security.getSecurityAnswerHash()));
        }

        userSecurityDao.save(security);
        LoggerUtil.logRegistration(security.getUserId(), "security-created");
    }

    @Override
    public UserSecurity getByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        return userSecurityDao.findByUserId(userId);
    }

    @Override
    public void updatePassword(Long userId, String newPassword) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("New password cannot be empty");
        }

        String hashedPassword = SecurityUtil.hash(newPassword);
        userSecurityDao.updatePassword(userId, hashedPassword);

        LoggerUtil.logPasswordChange(userId);
    }

    @Override
    public void updateTransactionPin(Long userId, String newPin) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        if (newPin == null || newPin.isBlank()) {
            throw new IllegalArgumentException("New PIN cannot be empty");
        }

        String hashedPin = SecurityUtil.hash(newPin);
        userSecurityDao.updateTransactionPin(userId, hashedPin);

        LoggerUtil.logSecurityEvent("PIN_CHANGED", userId, "Transaction PIN updated");
    }

    @Override
    public void updateTwoFactorStatus(Long userId, boolean enabled) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        userSecurityDao.updateTwoFactorStatus(userId, enabled);
    }

    @Override
    public boolean validatePassword(Long userId, String plainPassword) throws AuthenticationException {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        if (plainPassword == null || plainPassword.isBlank()) {
            return false;
        }

        UserSecurity security = userSecurityDao.findByUserId(userId);
        if (security == null) {
            throw new ResourceNotFoundException("Security record not found for userId: " + userId);
        }

        // Check if account is locked
        if (security.isAccountLocked()) {
            LoggerUtil.logSecurityEvent("LOGIN_BLOCKED", userId,
                    "Account is locked until: " + security.getAccountLockedUntil());
            throw new AuthenticationException(
                    "Account is locked. Try again after: " + security.getAccountLockedUntil());
        }

        boolean valid = SecurityUtil.verifyHash(plainPassword, security.getPasswordHash());

        if (valid) {
            // Reset failed attempts on successful login
            if (security.getFailedLoginAttempts() > 0) {
                userSecurityDao.updateFailedLoginAttempts(userId, 0);
            }
            LoggerUtil.logLogin(userId, null, true);
            return true;
        } else {
            // Increment failed attempts
            int newAttempts = security.getFailedLoginAttempts() + 1;
            userSecurityDao.updateFailedLoginAttempts(userId, newAttempts);

            LoggerUtil.logLogin(userId, null, false);

            // Lock account if max attempts exceeded
            if (newAttempts >= MAX_FAILED_ATTEMPTS) {
                LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES);
                userSecurityDao.lockAccount(userId, Timestamp.valueOf(lockUntil));
                LoggerUtil.logAccountLocked(userId, "Exceeded max failed attempts (" + MAX_FAILED_ATTEMPTS + ")");
                throw new AuthenticationException(
                        "Account locked due to too many failed attempts. Try again after: " + lockUntil);
            }

            return false;
        }
    }

    @Override
    public boolean validateTransactionPin(Long userId, String plainPin) {
        if (userId == null || plainPin == null || plainPin.isBlank()) {
            return false;
        }

        UserSecurity security = userSecurityDao.findByUserId(userId);
        if (security == null || security.getTransactionPinHash() == null) {
            return false;
        }

        return SecurityUtil.verifyHash(plainPin, security.getTransactionPinHash());
    }

    @Override
    public String generateOtp(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }

        // Generate 6-digit OTP
        String otp = String.format("%06d", (int) (Math.random() * 1000000));
        String otpHash = SecurityUtil.hash(otp);
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(OTP_VALIDITY_MINUTES);

        userSecurityDao.updateOtp(userId, otpHash, Timestamp.valueOf(expiresAt));

        LoggerUtil.logSecurityEvent("OTP_GENERATED", userId, "OTP valid until: " + expiresAt);

        // Return plain OTP to be shown to user (in real app, would be sent via
        // SMS/email)
        return otp;
    }

    @Override
    public boolean validateOtp(Long userId, String otp) {
        if (userId == null || otp == null || otp.isBlank()) {
            return false;
        }

        UserSecurity security = userSecurityDao.findByUserId(userId);
        if (security == null || security.getLastOtpHash() == null) {
            return false;
        }

        // Check if OTP has expired
        if (security.getOtpExpiresAt() != null && LocalDateTime.now().isAfter(security.getOtpExpiresAt())) {
            LoggerUtil.logSecurityEvent("OTP_EXPIRED", userId, "OTP has expired");
            return false;
        }

        boolean valid = SecurityUtil.verifyHash(otp, security.getLastOtpHash());

        if (valid) {
            // Clear OTP after successful validation
            userSecurityDao.updateOtp(userId, null, null);
            LoggerUtil.logSecurityEvent("OTP_VALIDATED", userId, "OTP validated successfully");
        }

        return valid;
    }

    @Override
    public void unlockAccount(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        userSecurityDao.unlockAccount(userId);
    }

    @Override
    public boolean verifySecurityAnswer(Long userId, String plainAnswer) {
        if (userId == null || plainAnswer == null || plainAnswer.isBlank()) {
            return false;
        }

        UserSecurity security = userSecurityDao.findByUserId(userId);
        if (security == null || security.getSecurityAnswerHash() == null) {
            return false;
        }

        return SecurityUtil.verifyHash(plainAnswer, security.getSecurityAnswerHash());
    }
}

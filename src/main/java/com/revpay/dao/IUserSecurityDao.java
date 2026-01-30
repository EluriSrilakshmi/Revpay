package com.revpay.dao;

import com.revpay.model.UserSecurity;

import java.sql.Timestamp;

/**
 * DAO interface for UserSecurity entity.
 */
public interface IUserSecurityDao {

    void save(UserSecurity security);

    UserSecurity findByUserId(Long userId);

    void updatePassword(Long userId, String passwordHash);

    void updateTransactionPin(Long userId, String pinHash);

    void updateTwoFactorStatus(Long userId, boolean enabled);

    void updateFailedLoginAttempts(Long userId, int attempts);

    void lockAccount(Long userId, Timestamp lockedUntil);

    void unlockAccount(Long userId);

    void updateOtp(Long userId, String otpHash, Timestamp expiresAt);
}

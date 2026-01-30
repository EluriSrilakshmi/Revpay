package com.revpay.service;

import com.revpay.exception.AuthenticationException;
import com.revpay.model.UserSecurity;

/**
 * Service interface for UserSecurity operations.
 */
public interface IUserSecurityService {

    void createUserSecurity(UserSecurity security);

    UserSecurity getByUserId(Long userId);

    void updatePassword(Long userId, String newPassword);

    void updateTransactionPin(Long userId, String newPin);

    void updateTwoFactorStatus(Long userId, boolean enabled);

    /**
     * Validates password and handles failed login tracking/account locking.
     * 
     * @return true if password is valid, false otherwise
     */
    boolean validatePassword(Long userId, String plainPassword) throws AuthenticationException;

    /**
     * Validates transaction PIN.
     */
    boolean validateTransactionPin(Long userId, String plainPin);

    /**
     * Generates a temporary OTP for two-factor authentication.
     * 
     * @return the generated OTP (to be shown to user)
     */
    String generateOtp(Long userId);

    /**
     * Validates the OTP entered by user.
     */
    boolean validateOtp(Long userId, String otp);

    /**
     * Unlocks a locked account.
     */
    void unlockAccount(Long userId);

    /**
     * Verifies if the security answer provided by the user matches the stored one.
     */
    boolean verifySecurityAnswer(Long userId, String plainAnswer);
}

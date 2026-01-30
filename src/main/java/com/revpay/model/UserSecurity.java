package com.revpay.model;

import java.time.LocalDateTime;

/**
 * UserSecurity model for storing sensitive authentication data.
 * Separated from User for security and audit purposes.
 */
public class UserSecurity {
    private Long userId;
    private String passwordHash;
    private String transactionPinHash;
    private String securityQuestion;
    private String securityAnswerHash;
    private boolean twoFactorEnabled;
    private int failedLoginAttempts;
    private LocalDateTime accountLockedUntil;
    private String lastOtpHash;
    private LocalDateTime otpExpiresAt;

    public UserSecurity() {
    }

    // Getters
    public Long getUserId() {
        return userId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getTransactionPinHash() {
        return transactionPinHash;
    }

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public String getSecurityAnswerHash() {
        return securityAnswerHash;
    }

    public boolean isTwoFactorEnabled() {
        return twoFactorEnabled;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public LocalDateTime getAccountLockedUntil() {
        return accountLockedUntil;
    }

    public String getLastOtpHash() {
        return lastOtpHash;
    }

    public LocalDateTime getOtpExpiresAt() {
        return otpExpiresAt;
    }

    // Setters
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setTransactionPinHash(String transactionPinHash) {
        this.transactionPinHash = transactionPinHash;
    }

    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }

    public void setSecurityAnswerHash(String securityAnswerHash) {
        this.securityAnswerHash = securityAnswerHash;
    }

    public void setTwoFactorEnabled(boolean twoFactorEnabled) {
        this.twoFactorEnabled = twoFactorEnabled;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public void setAccountLockedUntil(LocalDateTime accountLockedUntil) {
        this.accountLockedUntil = accountLockedUntil;
    }

    public void setLastOtpHash(String lastOtpHash) {
        this.lastOtpHash = lastOtpHash;
    }

    public void setOtpExpiresAt(LocalDateTime otpExpiresAt) {
        this.otpExpiresAt = otpExpiresAt;
    }

    /**
     * Checks if the account is currently locked.
     */
    public boolean isAccountLocked() {
        return accountLockedUntil != null && LocalDateTime.now().isBefore(accountLockedUntil);
    }

    @Override
    public String toString() {
        return "UserSecurity{" +
                "userId=" + userId +
                ", twoFactorEnabled=" + twoFactorEnabled +
                ", failedLoginAttempts=" + failedLoginAttempts +
                ", accountLockedUntil=" + accountLockedUntil +
                '}';
    }
}

package com.revpay.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Wallet model representing user's money balance.
 * Uses BigDecimal for precise monetary calculations.
 */
public class Wallet {
    private Long walletId;
    private Long userId;
    private BigDecimal balance;
    private String currency;
    private boolean active;
    private LocalDateTime createdAt;

    public Wallet() {
        this.balance = BigDecimal.ZERO;
        this.currency = "USD";
        this.active = true;
    }

    // Getters
    public Long getWalletId() {
        return walletId;
    }

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setWalletId(Long walletId) {
        this.walletId = walletId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Wallet{" +
                "walletId=" + walletId +
                ", userId=" + userId +
                ", balance=" + balance +
                ", currency='" + currency + '\'' +
                ", active=" + active +
                ", createdAt=" + createdAt +
                '}';
    }
}

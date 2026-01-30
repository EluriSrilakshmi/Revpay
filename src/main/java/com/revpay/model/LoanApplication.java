package com.revpay.model;

import com.revpay.enums.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * LoanApplication model for business loans.
 * Uses BigDecimal for precise monetary calculations.
 */
public class LoanApplication {
    private Long loanId;
    private Long businessId;
    private BigDecimal amount;
    private BigDecimal interestRate;
    private String purpose;
    private LoanStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public LoanApplication() {
    }

    // Getters
    public Long getLoanId() {
        return loanId;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public String getPurpose() {
        return purpose;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    // Setters
    public void setLoanId(Long loanId) {
        this.loanId = loanId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    @Override
    public String toString() {
        return "LoanApplication{" +
                "loanId=" + loanId +
                ", businessId=" + businessId +
                ", amount=" + amount +
                ", interestRate=" + interestRate +
                ", purpose='" + purpose + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}

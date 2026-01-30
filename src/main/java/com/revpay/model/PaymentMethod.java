package com.revpay.model;

import com.revpay.enums.PaymentType;

import java.time.LocalDateTime;

/**
 * PaymentMethod model for storing encrypted card/bank details.
 */
public class PaymentMethod {
    private Long paymentMethodId;
    private Long userId;
    private PaymentType paymentType;
    private String encryptedDetails;
    private boolean isDefault;
    private String nickname;
    private LocalDateTime createdAt;

    public PaymentMethod() {
    }

    // Getters
    public Long getPaymentMethodId() {
        return paymentMethodId;
    }

    public Long getUserId() {
        return userId;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public String getEncryptedDetails() {
        return encryptedDetails;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public String getNickname() {
        return nickname;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setPaymentMethodId(Long paymentMethodId) {
        this.paymentMethodId = paymentMethodId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setPaymentType(PaymentType paymentType) {
        this.paymentType = paymentType;
    }

    public void setEncryptedDetails(String encryptedDetails) {
        this.encryptedDetails = encryptedDetails;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "PaymentMethod{" +
                "paymentMethodId=" + paymentMethodId +
                ", userId=" + userId +
                ", paymentType=" + paymentType +
                ", nickname='" + nickname + '\'' +
                ", isDefault=" + isDefault +
                '}';
    }
}

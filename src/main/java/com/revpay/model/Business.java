package com.revpay.model;

import java.time.LocalDateTime;

/**
 * Business model representing a registered merchant/business.
 */
public class Business {
    private Long businessId;
    private Long userId;
    private String businessName;
    private String businessType;
    private String taxId;
    private String address;
    private boolean verified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Business() {
    }

    // Getters
    public Long getBusinessId() {
        return businessId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getBusinessName() {
        return businessName;
    }

    public String getBusinessType() {
        return businessType;
    }

    public String getTaxId() {
        return taxId;
    }

    public String getAddress() {
        return address;
    }

    public boolean isVerified() {
        return verified;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // Setters
    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Business{" +
                "businessId=" + businessId +
                ", userId=" + userId +
                ", businessName='" + businessName + '\'' +
                ", verified=" + verified +
                '}';
    }
}

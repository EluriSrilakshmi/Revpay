package com.revpay.model;

import com.revpay.enums.RequestStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MoneyRequest model for peer-to-peer money requests.
 * Uses BigDecimal for precise monetary calculations.
 */
public class MoneyRequest {
    private Long requestId;
    private Long fromUserId;
    private Long toUserId;
    private BigDecimal amount;
    private RequestStatus status;
    private String note;
    private LocalDateTime createdAt;

    public MoneyRequest() {
    }

    // Getters
    public Long getRequestId() {
        return requestId;
    }

    public Long getFromUserId() {
        return fromUserId;
    }

    public Long getToUserId() {
        return toUserId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public void setFromUserId(Long fromUserId) {
        this.fromUserId = fromUserId;
    }

    public void setToUserId(Long toUserId) {
        this.toUserId = toUserId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "MoneyRequest{" +
                "requestId=" + requestId +
                ", fromUserId=" + fromUserId +
                ", toUserId=" + toUserId +
                ", amount=" + amount +
                ", status=" + status +
                ", note='" + note + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}

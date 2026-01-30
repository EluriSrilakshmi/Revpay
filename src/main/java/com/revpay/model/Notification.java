package com.revpay.model;


import com.revpay.enums.NotificationType;

import java.time.LocalDateTime;

public class Notification {
    private Long notificationId;
    private Long userId;
    private NotificationType type;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;

    public Notification() {}

    public Long getNotificationId() { return notificationId; }
    public Long getUserId() { return userId; }
    public NotificationType getType() { return type; }
    public String getMessage() { return message; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setType(NotificationType type) { this.type = type; }
    public void setMessage(String message) { this.message = message; }
    public void setRead(boolean read) { this.read = read; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Notification{" +
                "notificationId=" + notificationId +
                ", userId=" + userId +
                ", type=" + type +
                ", message='" + message + '\'' +
                ", read=" + read +
                ", createdAt=" + createdAt +
                '}';
    }
}

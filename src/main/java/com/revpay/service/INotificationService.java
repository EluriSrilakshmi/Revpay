package com.revpay.service;

import com.revpay.model.Notification;

import java.util.List;

public interface INotificationService {

    void sendNotification(Notification notification);

    List<Notification> getNotificationsForUser(Long userId);

    void markAsRead(Long notificationId);
}

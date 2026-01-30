package com.revpay.service.impl;

import com.revpay.dao.INotificationDao;
import com.revpay.dao.impl.NotificationDaoImpl;
import com.revpay.model.Notification;
import com.revpay.service.INotificationService;
import com.revpay.util.LoggerUtil;

import java.util.List;

/**
 * Service implementation for Notification operations.
 */
public class NotificationServiceImpl implements INotificationService {

    private final INotificationDao notificationDao = new NotificationDaoImpl();

    @Override
    public void sendNotification(Notification notification) {
        if (notification == null) {
            throw new IllegalArgumentException("Notification data cannot be null");
        }
        if (notification.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required for notification");
        }

        notification.setRead(false);

        notificationDao.save(notification);
        LoggerUtil.info("Notification sent: userId={}, type={}", notification.getUserId(), notification.getType());
    }

    @Override
    public List<Notification> getNotificationsForUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return notificationDao.findByUserId(userId);
    }

    @Override
    public void markAsRead(Long notificationId) {
        if (notificationId == null) {
            throw new IllegalArgumentException("Notification ID cannot be null");
        }
        notificationDao.markAsRead(notificationId);
        LoggerUtil.debug("Notification marked as read: id={}", notificationId);
    }
}

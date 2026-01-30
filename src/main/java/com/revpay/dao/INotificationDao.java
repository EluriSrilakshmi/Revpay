package com.revpay.dao;

import com.revpay.model.Notification;
import java.util.List;

public interface INotificationDao {

    void save(Notification notification);

    List<Notification> findByUserId(Long userId);

    void markAsRead(Long notificationId);
}

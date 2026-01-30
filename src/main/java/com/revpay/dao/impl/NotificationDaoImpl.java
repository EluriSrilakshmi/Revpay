package com.revpay.dao.impl;

import com.revpay.dao.INotificationDao;
import com.revpay.enums.NotificationType;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.Notification;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO implementation for Notification entity.
 */
public class NotificationDaoImpl implements INotificationDao {

    private static final String INSERT_SQL = """
            INSERT INTO notifications (notification_id, user_id, type, message, is_read)
            VALUES (notifications_seq.NEXTVAL, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_USER_ID = """
            SELECT notification_id, user_id, type, message, is_read, created_at
            FROM notifications WHERE user_id = ? ORDER BY created_at DESC
            """;

    private static final String UPDATE_READ_STATUS = """
            UPDATE notifications SET is_read = 1 WHERE notification_id = ?
            """;

    @Override
    public void save(Notification notification) {
        LoggerUtil.logDaoOperation("NotificationDao", "save",
                "Saving notification for user: " + notification.getUserId());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL, new String[] { "NOTIFICATION_ID" })) {

            ps.setLong(1, notification.getUserId());
            ps.setString(2, notification.getType().name());
            ps.setString(3, notification.getMessage());
            ps.setInt(4, notification.isRead() ? 1 : 0);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        notification.setNotificationId(rs.getLong(1));
                    }
                }
            }
            LoggerUtil.debug("Notification saved: id={}, userId={}", notification.getNotificationId(),
                    notification.getUserId());
        } catch (SQLException e) {
            LoggerUtil.logDaoError("NotificationDao", "save", e);
            throw new DatabaseOperationException("Failed to save notification", e);
        }
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        LoggerUtil.logDaoOperation("NotificationDao", "findByUserId", "Finding notifications for user: " + userId);
        List<Notification> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_USER_ID)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToNotification(rs));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("NotificationDao", "findByUserId", e);
            throw new DatabaseOperationException("Failed to find notifications for user: " + userId, e);
        }
        return list;
    }

    @Override
    public void markAsRead(Long notificationId) {
        LoggerUtil.logDaoOperation("NotificationDao", "markAsRead", "Marking read: " + notificationId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_READ_STATUS)) {

            ps.setLong(1, notificationId);
            ps.executeUpdate();
            LoggerUtil.debug("Notification marked as read: id={}", notificationId);
        } catch (SQLException e) {
            LoggerUtil.logDaoError("NotificationDao", "markAsRead", e);
            throw new DatabaseOperationException("Failed to update notification status", e);
        }
    }

    private Notification mapRowToNotification(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationId(rs.getLong("notification_id"));
        n.setUserId(rs.getLong("user_id"));
        n.setType(NotificationType.valueOf(rs.getString("type")));
        n.setMessage(rs.getString("message"));
        n.setRead(rs.getInt("is_read") == 1);

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
            n.setCreatedAt(createdAt.toLocalDateTime());

        return n;
    }
}

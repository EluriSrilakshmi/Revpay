package com.revpay.dao.impl;

import com.revpay.dao.IUserDao;
import com.revpay.enums.UserRole;
import com.revpay.enums.UserStatus;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.User;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO implementation for User entity.
 */
public class UserDaoImpl implements IUserDao {

    private static final String INSERT_SQL = """
            INSERT INTO users (user_id, full_name, email, phone, role, status)
            VALUES (users_seq.NEXTVAL, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_ID = """
            SELECT user_id, full_name, email, phone, role, status, created_at
            FROM users WHERE user_id = ?
            """;

    private static final String SELECT_BY_EMAIL_OR_PHONE = """
            SELECT user_id, full_name, email, phone, role, status, created_at
            FROM users WHERE email = ? OR phone = ?
            """;

    private static final String SELECT_ALL = """
            SELECT user_id, full_name, email, phone, role, status, created_at
            FROM users ORDER BY created_at DESC
            """;

    private static final String UPDATE_SQL = """
            UPDATE users SET full_name = ?, email = ?, phone = ?, role = ?, status = ?, updated_at = SYSTIMESTAMP
            WHERE user_id = ?
            """;

    private static final String UPDATE_STATUS = """
            UPDATE users SET status = ?, updated_at = SYSTIMESTAMP WHERE user_id = ?
            """;

    private static final String DELETE_SQL = "DELETE FROM users WHERE user_id = ?";

    @Override
    public void save(User user) {
        LoggerUtil.logDaoOperation("UserDao", "save", "Saving user: " + user.getEmail());

        String insertWithReturn = """
                INSERT INTO users (user_id, full_name, email, phone, role, status)
                VALUES (users_seq.NEXTVAL, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(insertWithReturn, new String[] { "USER_ID" })) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getStatus().name());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setUserId(rs.getLong(1));
                    }
                }
            }

            LoggerUtil.info("User saved successfully: userId={}, email={}", user.getUserId(), user.getEmail());

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserDao", "save", e);
            throw new DatabaseOperationException("Failed to save user: " + user.getEmail(), e);
        }
    }

    @Override
    public User findById(Long userId) {
        LoggerUtil.logDaoOperation("UserDao", "findById", "Finding user by id: " + userId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserDao", "findById", e);
            throw new DatabaseOperationException("Failed to find user by id: " + userId, e);
        }
        return null;
    }

    @Override
    public User findByEmailOrPhone(String value) {
        LoggerUtil.logDaoOperation("UserDao", "findByEmailOrPhone", "Finding user: " + value);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_EMAIL_OR_PHONE)) {

            ps.setString(1, value);
            ps.setString(2, value);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserDao", "findByEmailOrPhone", e);
            throw new DatabaseOperationException("Failed to find user by email/phone: " + value, e);
        }
        return null;
    }

    @Override
    public List<User> findAll() {
        LoggerUtil.logDaoOperation("UserDao", "findAll", "Fetching all users");
        List<User> users = new ArrayList<>();

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_ALL);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserDao", "findAll", e);
            throw new DatabaseOperationException("Failed to fetch all users", e);
        }
        return users;
    }

    @Override
    public void update(User user) {
        LoggerUtil.logDaoOperation("UserDao", "update", "Updating user: " + user.getUserId());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getStatus().name());
            ps.setLong(6, user.getUserId());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                LoggerUtil.warn("No user found with id: " + user.getUserId());
            } else {
                LoggerUtil.info("User updated successfully: userId={}", user.getUserId());
            }

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserDao", "update", e);
            throw new DatabaseOperationException("Failed to update user: " + user.getUserId(), e);
        }
    }

    @Override
    public void updateStatus(Long userId, String status) {
        LoggerUtil.logDaoOperation("UserDao", "updateStatus", "Updating status for userId: " + userId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_STATUS)) {

            ps.setString(1, status);
            ps.setLong(2, userId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                LoggerUtil.warn("No user found with id: " + userId);
            } else {
                LoggerUtil.info("User status updated: userId={}, status={}", userId, status);
            }

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserDao", "updateStatus", e);
            throw new DatabaseOperationException("Failed to update user status: " + userId, e);
        }
    }

    @Override
    public void deleteById(Long userId) {
        LoggerUtil.logDaoOperation("UserDao", "deleteById", "Deleting user: " + userId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setLong(1, userId);
            ps.executeUpdate();

            LoggerUtil.info("User deleted: userId={}", userId);

        } catch (SQLException e) {
            LoggerUtil.logDaoError("UserDao", "deleteById", e);
            throw new DatabaseOperationException("Failed to delete user: " + userId, e);
        }
    }

    /**
     * Maps a ResultSet row to a User object.
     */
    private User mapRowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        user.setStatus(UserStatus.valueOf(rs.getString("status")));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }

        return user;
    }
}

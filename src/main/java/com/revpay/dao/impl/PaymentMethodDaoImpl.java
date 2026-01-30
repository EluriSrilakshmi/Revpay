package com.revpay.dao.impl;

import com.revpay.dao.IPaymentMethodDao;
import com.revpay.enums.PaymentType;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.PaymentMethod;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO implementation for PaymentMethod entity.
 */
public class PaymentMethodDaoImpl implements IPaymentMethodDao {

    private static final String INSERT_SQL = """
            INSERT INTO payment_methods (payment_method_id, user_id, payment_type, encrypted_details, is_default, nickname)
            VALUES (payment_methods_seq.NEXTVAL, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_USER_ID = """
            SELECT payment_method_id, user_id, payment_type, encrypted_details, is_default, nickname, created_at
            FROM payment_methods WHERE user_id = ?
            """;

    private static final String SELECT_DEFAULT_BY_USER_ID = """
            SELECT payment_method_id, user_id, payment_type, encrypted_details, is_default, nickname, created_at
            FROM payment_methods WHERE user_id = ? AND is_default = 1
            """;

    private static final String SELECT_BY_ID = """
            SELECT payment_method_id, user_id, payment_type, encrypted_details, is_default, nickname, created_at
            FROM payment_methods WHERE payment_method_id = ?
            """;

    private static final String RESET_DEFAULTS = "UPDATE payment_methods SET is_default = 0 WHERE user_id = ?";
    private static final String SET_DEFAULT = "UPDATE payment_methods SET is_default = 1 WHERE payment_method_id = ?";
    private static final String DELETE_SQL = "DELETE FROM payment_methods WHERE payment_method_id = ?";

    @Override
    public void save(PaymentMethod method) {
        LoggerUtil.logDaoOperation("PaymentMethodDao", "save", "Saving payment method for user: " + method.getUserId());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL, new String[] { "PAYMENT_METHOD_ID" })) {

            ps.setLong(1, method.getUserId());
            ps.setString(2, method.getPaymentType().name());
            ps.setString(3, method.getEncryptedDetails());
            ps.setInt(4, method.isDefault() ? 1 : 0);
            ps.setString(5, method.getNickname());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        method.setPaymentMethodId(rs.getLong(1));
                    }
                }
            }
            LoggerUtil.info("Payment method saved: id={}, type={}", method.getPaymentMethodId(),
                    method.getPaymentType());
        } catch (SQLException e) {
            LoggerUtil.logDaoError("PaymentMethodDao", "save", e);
            throw new DatabaseOperationException("Failed to save payment method", e);
        }
    }

    @Override
    public List<PaymentMethod> findByUserId(Long userId) {
        LoggerUtil.logDaoOperation("PaymentMethodDao", "findByUserId", "Finding payment methods for user: " + userId);
        List<PaymentMethod> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_USER_ID)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToPaymentMethod(rs));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("PaymentMethodDao", "findByUserId", e);
            throw new DatabaseOperationException("Failed to find payment methods for user: " + userId, e);
        }
        return list;
    }

    @Override
    public Optional<PaymentMethod> findDefaultByUserId(Long userId) {
        LoggerUtil.logDaoOperation("PaymentMethodDao", "findDefaultByUserId",
                "Finding default payment method for user: " + userId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_DEFAULT_BY_USER_ID)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToPaymentMethod(rs));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("PaymentMethodDao", "findDefaultByUserId", e);
            throw new DatabaseOperationException("Failed to find default payment method", e);
        }
        return Optional.empty();
    }

    @Override
    public PaymentMethod findById(Long methodId) {
        LoggerUtil.logDaoOperation("PaymentMethodDao", "findById", "Finding PM: " + methodId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {

            ps.setLong(1, methodId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToPaymentMethod(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("PaymentMethodDao", "findById", e);
            throw new DatabaseOperationException("Failed to find payment method with ID: " + methodId, e);
        }
        return null;
    }

    @Override
    public void update(PaymentMethod method) {
        LoggerUtil.logDaoOperation("PaymentMethodDao", "update", "Updating PM: " + method.getPaymentMethodId());
        String sql = "UPDATE payment_methods SET payment_type = ?, encrypted_details = ?, is_default = ?, nickname = ? WHERE payment_method_id = ?";
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, method.getPaymentType().name());
            ps.setString(2, method.getEncryptedDetails());
            ps.setInt(3, method.isDefault() ? 1 : 0);
            ps.setString(4, method.getNickname());
            ps.setLong(5, method.getPaymentMethodId());

            ps.executeUpdate();
            LoggerUtil.info("Payment method updated: id={}", method.getPaymentMethodId());
        } catch (SQLException e) {
            LoggerUtil.logDaoError("PaymentMethodDao", "update", e);
            throw new DatabaseOperationException("Failed to update payment method", e);
        }
    }

    @Override
    public void setDefault(Long userId, Long paymentMethodId) {
        LoggerUtil.logDaoOperation("PaymentMethodDao", "setDefault",
                "Setting default PM: " + paymentMethodId + " for user: " + userId);
        Connection con = null;
        try {
            con = DBUtil.getConnection();
            con.setAutoCommit(false);

            // 1. Reset all to non-default
            try (PreparedStatement psReset = con.prepareStatement(RESET_DEFAULTS)) {
                psReset.setLong(1, userId);
                psReset.executeUpdate();
            }

            // 2. Set specific one as default
            try (PreparedStatement psSet = con.prepareStatement(SET_DEFAULT)) {
                psSet.setLong(1, paymentMethodId);
                psSet.executeUpdate();
            }

            con.commit();
            LoggerUtil.info("Default payment method updated: userId={}, pmId={}", userId, paymentMethodId);
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    /* ignore */ }
            }
            LoggerUtil.logDaoError("PaymentMethodDao", "setDefault", e);
            throw new DatabaseOperationException("Failed to set default payment method", e);
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    /* ignore */ }
            }
        }
    }

    @Override
    public void deleteById(Long paymentMethodId) {
        LoggerUtil.logDaoOperation("PaymentMethodDao", "deleteById", "Deleting PM: " + paymentMethodId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setLong(1, paymentMethodId);
            ps.executeUpdate();
            LoggerUtil.info("Payment method deleted: id={}", paymentMethodId);
        } catch (SQLException e) {
            LoggerUtil.logDaoError("PaymentMethodDao", "deleteById", e);
            throw new DatabaseOperationException("Failed to delete payment method", e);
        }
    }

    @Override
    public boolean existsById(Long paymentMethodId) {
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con
                        .prepareStatement("SELECT 1 FROM payment_methods WHERE payment_method_id = ?")) {
            ps.setLong(1, paymentMethodId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error checking existence", e);
        }
    }

    private PaymentMethod mapRowToPaymentMethod(ResultSet rs) throws SQLException {
        PaymentMethod pm = new PaymentMethod();
        pm.setPaymentMethodId(rs.getLong("payment_method_id"));
        pm.setUserId(rs.getLong("user_id"));
        pm.setPaymentType(PaymentType.valueOf(rs.getString("payment_type")));
        pm.setEncryptedDetails(rs.getString("encrypted_details"));
        pm.setDefault(rs.getInt("is_default") == 1);
        pm.setNickname(rs.getString("nickname"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
            pm.setCreatedAt(createdAt.toLocalDateTime());

        return pm;
    }
}

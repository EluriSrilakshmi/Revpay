package com.revpay.dao.impl;

import com.revpay.dao.ITransactionDao;
import com.revpay.enums.TransactionStatus;
import com.revpay.enums.TransactionType;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.Transaction;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO implementation for Transaction entity.
 */
public class TransactionDaoImpl implements ITransactionDao {

    private static final String INSERT_SQL = """
            INSERT INTO transactions
            (transaction_id, from_user_id, to_user_id, amount, type, status, description)
            VALUES (transactions_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_USER_ID = """
            SELECT transaction_id, from_user_id, to_user_id, amount, type, status, description, created_at
            FROM transactions
            WHERE from_user_id = ? OR to_user_id = ?
            ORDER BY created_at DESC
            """;

    private static final String SELECT_BY_ID = """
            SELECT transaction_id, from_user_id, to_user_id, amount, type, status, description, created_at
            FROM transactions WHERE transaction_id = ?
            """;

    @Override
    public void save(Transaction tx) {
        LoggerUtil.logDaoOperation("TransactionDao", "save",
                "Saving transaction: from=" + tx.getFromUserId() + ", to=" + tx.getToUserId());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL, new String[] { "TRANSACTION_ID" })) {

            // from_user_id can be null for ADD_MONEY
            if (tx.getFromUserId() != null) {
                ps.setLong(1, tx.getFromUserId());
            } else {
                ps.setNull(1, Types.NUMERIC);
            }

            // to_user_id can be null for WITHDRAW
            if (tx.getToUserId() != null) {
                ps.setLong(2, tx.getToUserId());
            } else {
                ps.setNull(2, Types.NUMERIC);
            }

            ps.setBigDecimal(3, tx.getAmount());
            ps.setString(4, tx.getType().name());
            ps.setString(5, tx.getStatus().name());
            ps.setString(6, tx.getDescription());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        tx.setTransactionId(rs.getLong(1));
                    }
                }
            }

            LoggerUtil.logTransaction(tx.getTransactionId(), tx.getFromUserId(), tx.getToUserId(),
                    tx.getAmount().toString(), tx.getType().name(), tx.getStatus().name());

        } catch (SQLException e) {
            LoggerUtil.logDaoError("TransactionDao", "save", e);
            throw new DatabaseOperationException("Failed to save transaction", e);
        }
    }

    @Override
    public List<Transaction> findByUserId(Long userId) {
        LoggerUtil.logDaoOperation("TransactionDao", "findByUserId", "Finding transactions for userId: " + userId);
        List<Transaction> transactions = new ArrayList<>();

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_USER_ID)) {

            ps.setLong(1, userId);
            ps.setLong(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRowToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("TransactionDao", "findByUserId", e);
            throw new DatabaseOperationException("Failed to find transactions for userId: " + userId, e);
        }
        return transactions;
    }

    public Transaction findById(Long transactionId) {
        LoggerUtil.logDaoOperation("TransactionDao", "findById", "Finding transaction: " + transactionId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {

            ps.setLong(1, transactionId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTransaction(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("TransactionDao", "findById", e);
            throw new DatabaseOperationException("Failed to find transaction: " + transactionId, e);
        }
        return null;
    }

    /**
     * Maps a ResultSet row to a Transaction object.
     */
    private Transaction mapRowToTransaction(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction();
        tx.setTransactionId(rs.getLong("transaction_id"));

        long fromUserId = rs.getLong("from_user_id");
        tx.setFromUserId(rs.wasNull() ? null : fromUserId);

        long toUserId = rs.getLong("to_user_id");
        tx.setToUserId(rs.wasNull() ? null : toUserId);

        tx.setAmount(rs.getBigDecimal("amount"));
        tx.setType(TransactionType.valueOf(rs.getString("type")));
        tx.setStatus(TransactionStatus.valueOf(rs.getString("status")));
        tx.setDescription(rs.getString("description"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            tx.setCreatedAt(createdAt.toLocalDateTime());
        }

        return tx;
    }
}

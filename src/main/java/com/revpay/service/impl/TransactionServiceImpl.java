package com.revpay.service.impl;

import com.revpay.dao.ITransactionDao;
import com.revpay.dao.IUserDao;
import com.revpay.dao.IWalletDao;
import com.revpay.dao.impl.TransactionDaoImpl;
import com.revpay.dao.impl.UserDaoImpl;
import com.revpay.dao.impl.WalletDaoImpl;
import com.revpay.enums.TransactionStatus;
import com.revpay.enums.TransactionType;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.exception.InsufficientBalanceException;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.Transaction;
import com.revpay.model.Wallet;
import com.revpay.service.ITransactionService;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service implementation for Transaction operations.
 * Includes transaction-safe money transfer.
 */
public class TransactionServiceImpl implements ITransactionService {

    private final ITransactionDao transactionDao = new TransactionDaoImpl();
    private final IWalletDao walletDao = new WalletDaoImpl();
    private final IUserDao userDao = new UserDaoImpl();

    @Override
    public void createTransaction(Transaction transaction) {
        validateTransaction(transaction);

        // Set created time if not provided
        if (transaction.getCreatedAt() == null) {
            transaction.setCreatedAt(LocalDateTime.now());
        }

        transactionDao.save(transaction);
        LoggerUtil.info("Transaction created: id={}, type={}",
                transaction.getTransactionId(), transaction.getType());
    }

    @Override
    public List<Transaction> getTransactionsByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        return transactionDao.findByUserId(userId);
    }

    /**
     * Transfers money from one user to another with proper transaction management.
     * Uses a single database connection with manual commit/rollback for atomicity.
     */
    @Override
    public Transaction transferMoney(Long fromUserId, String recipientInfo, BigDecimal amount, String description)
            throws InsufficientBalanceException {

        // Validate inputs
        if (fromUserId == null || recipientInfo == null || recipientInfo.isBlank()) {
            throw new IllegalArgumentException("FromUserId and Recipient Info are required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Connection conn = null;
        Transaction transaction = new Transaction();

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // Start transaction

            LoggerUtil.info("Starting money transfer: from={}, recipient={}, amount={}",
                    fromUserId, recipientInfo, amount);

            // Resolve recipient
            com.revpay.model.User recipient = userDao.findByEmailOrPhone(recipientInfo);
            if (recipient == null) {
                throw new ResourceNotFoundException("Recipient not found with identifier: " + recipientInfo);
            }
            Long toUserId = recipient.getUserId();

            if (fromUserId.equals(toUserId)) {
                throw new IllegalArgumentException("Cannot transfer money to yourself");
            }

            // Step 1: Lock and get sender's wallet
            Wallet senderWallet = findWalletWithLock(conn, fromUserId);
            if (senderWallet == null) {
                throw new ResourceNotFoundException("Sender wallet not found for userId: " + fromUserId);
            }

            // Step 2: Check sufficient balance
            if (senderWallet.getBalance().compareTo(amount) < 0) {
                LoggerUtil.warn("Insufficient balance for transfer: available={}, requested={}",
                        senderWallet.getBalance(), amount);
                throw new InsufficientBalanceException(
                        "Insufficient balance. Available: " + senderWallet.getBalance() + ", Requested: " + amount);
            }

            // Step 3: Lock and get receiver's wallet
            Wallet receiverWallet = findWalletWithLock(conn, toUserId);
            if (receiverWallet == null) {
                throw new ResourceNotFoundException("Receiver wallet not found for userId: " + toUserId);
            }

            // Step 4: Debit sender
            BigDecimal senderNewBalance = senderWallet.getBalance().subtract(amount);
            updateWalletBalance(conn, senderWallet.getWalletId(), senderNewBalance);

            // Step 5: Credit receiver
            BigDecimal receiverNewBalance = receiverWallet.getBalance().add(amount);
            updateWalletBalance(conn, receiverWallet.getWalletId(), receiverNewBalance);

            // Step 6: Create transaction record
            transaction.setFromUserId(fromUserId);
            transaction.setToUserId(toUserId);
            transaction.setAmount(amount);
            transaction.setType(TransactionType.TRANSFER);
            transaction.setStatus(TransactionStatus.COMPLETED);
            transaction.setDescription(description);
            transaction.setCreatedAt(LocalDateTime.now());

            saveTransaction(conn, transaction);

            // Step 7: Commit transaction
            conn.commit();

            LoggerUtil.logTransaction(transaction.getTransactionId(), fromUserId, toUserId,
                    amount.toString(), TransactionType.TRANSFER.name(), TransactionStatus.COMPLETED.name());
            LoggerUtil.logWalletUpdate(fromUserId, senderWallet.getBalance().toString(),
                    senderNewBalance.toString(), "TRANSFER_OUT");
            LoggerUtil.logWalletUpdate(toUserId, receiverWallet.getBalance().toString(),
                    receiverNewBalance.toString(), "TRANSFER_IN");

            LoggerUtil.info("Money transfer completed successfully: transactionId={}",
                    transaction.getTransactionId());

            return transaction;

        } catch (InsufficientBalanceException | ResourceNotFoundException e) {
            // Re-throw business exceptions after rollback
            rollbackQuietly(conn);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            LoggerUtil.error("Database error during money transfer", e);
            throw new DatabaseOperationException("Failed to transfer money", e);
        } finally {
            closeConnectionQuietly(conn);
        }
    }

    /**
     * Finds wallet with FOR UPDATE lock to prevent concurrent modifications.
     */
    private Wallet findWalletWithLock(Connection conn, Long userId) throws SQLException {
        String sql = "SELECT wallet_id, user_id, balance, currency, is_active, created_at " +
                "FROM wallets WHERE user_id = ? FOR UPDATE";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Wallet wallet = new Wallet();
                    wallet.setWalletId(rs.getLong("wallet_id"));
                    wallet.setUserId(rs.getLong("user_id"));
                    wallet.setBalance(rs.getBigDecimal("balance"));
                    wallet.setCurrency(rs.getString("currency"));
                    wallet.setActive(rs.getInt("is_active") == 1);
                    return wallet;
                }
            }
        }
        return null;
    }

    /**
     * Updates wallet balance within current transaction.
     */
    private void updateWalletBalance(Connection conn, Long walletId, BigDecimal balance) throws SQLException {
        String sql = "UPDATE wallets SET balance = ?, updated_at = SYSTIMESTAMP WHERE wallet_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, balance);
            ps.setLong(2, walletId);
            ps.executeUpdate();
        }
    }

    /**
     * Saves transaction within current database transaction.
     */
    private void saveTransaction(Connection conn, Transaction tx) throws SQLException {
        String sql = """
                INSERT INTO transactions
                (transaction_id, from_user_id, to_user_id, amount, type, status, description)
                VALUES (transactions_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql, new String[] { "TRANSACTION_ID" })) {
            if (tx.getFromUserId() != null) {
                ps.setLong(1, tx.getFromUserId());
            } else {
                ps.setNull(1, Types.NUMERIC);
            }

            if (tx.getToUserId() != null) {
                ps.setLong(2, tx.getToUserId());
            } else {
                ps.setNull(2, Types.NUMERIC);
            }

            ps.setBigDecimal(3, tx.getAmount());
            ps.setString(4, tx.getType().name());
            ps.setString(5, tx.getStatus().name());
            ps.setString(6, tx.getDescription());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    tx.setTransactionId(rs.getLong(1));
                }
            }
        }
    }

    private void validateTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        if (transaction.getAmount() == null || transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero");
        }
        if (transaction.getType() == null) {
            throw new IllegalArgumentException("Transaction type is required");
        }
        if (transaction.getStatus() == null) {
            throw new IllegalArgumentException("Transaction status is required");
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                LoggerUtil.error("Failed to rollback transaction", e);
            }
        }
    }

    private void closeConnectionQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true); // Reset auto-commit
                conn.close();
            } catch (SQLException e) {
                LoggerUtil.error("Failed to close connection", e);
            }
        }
    }
}

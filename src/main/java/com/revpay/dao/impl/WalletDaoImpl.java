package com.revpay.dao.impl;

import com.revpay.dao.IWalletDao;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.Wallet;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.math.BigDecimal;
import java.sql.*;

/**
 * DAO implementation for Wallet entity.
 */
public class WalletDaoImpl implements IWalletDao {

    private static final String INSERT_SQL = """
            INSERT INTO wallets (wallet_id, user_id, balance, currency, is_active)
            VALUES (wallets_seq.NEXTVAL, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_USER_ID = """
            SELECT wallet_id, user_id, balance, currency, is_active, created_at
            FROM wallets WHERE user_id = ?
            """;

    private static final String UPDATE_BALANCE = """
            UPDATE wallets SET balance = ?, updated_at = SYSTIMESTAMP WHERE wallet_id = ?
            """;

    private static final String UPDATE_ACTIVE = """
            UPDATE wallets SET is_active = ?, updated_at = SYSTIMESTAMP WHERE wallet_id = ?
            """;

    private static final String DELETE_SQL = "DELETE FROM wallets WHERE wallet_id = ?";

    @Override
    public void save(Wallet wallet) {
        LoggerUtil.logDaoOperation("WalletDao", "save", "Saving wallet for userId: " + wallet.getUserId());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL, new String[] { "WALLET_ID" })) {

            ps.setLong(1, wallet.getUserId());
            ps.setBigDecimal(2, wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO);
            ps.setString(3, wallet.getCurrency() != null ? wallet.getCurrency() : "USD");
            ps.setInt(4, wallet.isActive() ? 1 : 0);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        wallet.setWalletId(rs.getLong(1));
                    }
                }
            }

            LoggerUtil.info("Wallet saved: walletId={}, userId={}", wallet.getWalletId(), wallet.getUserId());

        } catch (SQLException e) {
            LoggerUtil.logDaoError("WalletDao", "save", e);
            throw new DatabaseOperationException("Failed to save wallet for userId: " + wallet.getUserId(), e);
        }
    }

    @Override
    public Wallet findByUserId(Long userId) {
        LoggerUtil.logDaoOperation("WalletDao", "findByUserId", "Finding wallet for userId: " + userId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_USER_ID)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToWallet(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("WalletDao", "findByUserId", e);
            throw new DatabaseOperationException("Failed to find wallet for userId: " + userId, e);
        }
        return null;
    }

    @Override
    public void updateBalance(Long walletId, BigDecimal balance) {
        LoggerUtil.logDaoOperation("WalletDao", "updateBalance",
                "Updating balance for walletId: " + walletId + " to: " + balance);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_BALANCE)) {

            ps.setBigDecimal(1, balance);
            ps.setLong(2, walletId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                LoggerUtil.warn("No wallet found with id: " + walletId);
            } else {
                LoggerUtil.logWalletUpdate(walletId, "N/A", balance.toString(), "UPDATE");
            }

        } catch (SQLException e) {
            LoggerUtil.logDaoError("WalletDao", "updateBalance", e);
            throw new DatabaseOperationException("Failed to update wallet balance: " + walletId, e);
        }
    }

    @Override
    public void deleteWallet(Long walletId) {
        LoggerUtil.logDaoOperation("WalletDao", "deleteWallet", "Deleting wallet: " + walletId);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setLong(1, walletId);
            ps.executeUpdate();

            LoggerUtil.info("Wallet deleted: walletId={}", walletId);

        } catch (SQLException e) {
            LoggerUtil.logDaoError("WalletDao", "deleteWallet", e);
            throw new DatabaseOperationException("Failed to delete wallet: " + walletId, e);
        }
    }

    @Override
    public void setActive(Long walletId, boolean active) {
        LoggerUtil.logDaoOperation("WalletDao", "setActive",
                "Setting wallet " + walletId + " active: " + active);

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_ACTIVE)) {

            ps.setInt(1, active ? 1 : 0);
            ps.setLong(2, walletId);
            ps.executeUpdate();

            LoggerUtil.info("Wallet active status updated: walletId={}, active={}", walletId, active);

        } catch (SQLException e) {
            LoggerUtil.logDaoError("WalletDao", "setActive", e);
            throw new DatabaseOperationException("Failed to update wallet active status: " + walletId, e);
        }
    }

    /**
     * Maps a ResultSet row to a Wallet object.
     */
    private Wallet mapRowToWallet(ResultSet rs) throws SQLException {
        Wallet wallet = new Wallet();
        wallet.setWalletId(rs.getLong("wallet_id"));
        wallet.setUserId(rs.getLong("user_id"));
        wallet.setBalance(rs.getBigDecimal("balance"));
        wallet.setCurrency(rs.getString("currency"));
        wallet.setActive(rs.getInt("is_active") == 1);

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            wallet.setCreatedAt(createdAt.toLocalDateTime());
        }

        return wallet;
    }
}

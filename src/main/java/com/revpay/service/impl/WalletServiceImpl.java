package com.revpay.service.impl;

import com.revpay.dao.ITransactionDao;
import com.revpay.dao.IWalletDao;
import com.revpay.dao.impl.TransactionDaoImpl;
import com.revpay.dao.impl.WalletDaoImpl;
import com.revpay.enums.TransactionStatus;
import com.revpay.enums.TransactionType;
import com.revpay.exception.InsufficientBalanceException;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.Transaction;
import com.revpay.model.Wallet;
import com.revpay.service.IWalletService;
import com.revpay.util.LoggerUtil;

import java.math.BigDecimal;

/**
 * Service implementation for Wallet operations.
 */
public class WalletServiceImpl implements IWalletService {

    private final IWalletDao walletDao = new WalletDaoImpl();
    private final ITransactionDao transactionDao = new TransactionDaoImpl();

    @Override
    public void createWallet(Wallet wallet) {
        if (wallet == null) {
            throw new IllegalArgumentException("Wallet cannot be null");
        }
        if (wallet.getUserId() == null) {
            throw new IllegalArgumentException("UserId is required for wallet creation");
        }

        // Set defaults
        if (wallet.getBalance() == null) {
            wallet.setBalance(BigDecimal.ZERO);
        }
        if (wallet.getCurrency() == null) {
            wallet.setCurrency("USD");
        }
        wallet.setActive(true);

        walletDao.save(wallet);
        LoggerUtil.info("Wallet created for userId: {}", wallet.getUserId());
    }

    @Override
    public Wallet getWalletByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        Wallet wallet = walletDao.findByUserId(userId);
        if (wallet == null) {
            throw new ResourceNotFoundException("Wallet not found for userId: " + userId);
        }
        return wallet;
    }

    @Override
    public void updateWalletBalance(Long walletId, BigDecimal balance) {
        if (walletId == null) {
            throw new IllegalArgumentException("WalletId cannot be null");
        }
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be null or negative");
        }
        walletDao.updateBalance(walletId, balance);
    }

    @Override
    public void addMoney(Long userId, BigDecimal amount) {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Wallet wallet = walletDao.findByUserId(userId);
        if (wallet == null) {
            throw new ResourceNotFoundException("Wallet not found for userId: " + userId);
        }

        BigDecimal oldBalance = wallet.getBalance();
        BigDecimal newBalance = oldBalance.add(amount);

        walletDao.updateBalance(wallet.getWalletId(), newBalance);

        // Record transaction
        Transaction tx = new Transaction();
        tx.setToUserId(userId);
        tx.setAmount(amount);
        tx.setType(TransactionType.ADD_MONEY);
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setDescription("Added money to wallet");
        transactionDao.save(tx);

        LoggerUtil.logWalletUpdate(userId, oldBalance.toString(), newBalance.toString(), "ADD_MONEY");
    }

    @Override
    public void withdrawMoney(Long userId, BigDecimal amount) throws InsufficientBalanceException {
        if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Wallet wallet = walletDao.findByUserId(userId);
        if (wallet == null) {
            throw new ResourceNotFoundException("Wallet not found for userId: " + userId);
        }

        BigDecimal oldBalance = wallet.getBalance();

        if (oldBalance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Available: " + oldBalance + ", Requested: " + amount);
        }

        BigDecimal newBalance = oldBalance.subtract(amount);
        walletDao.updateBalance(wallet.getWalletId(), newBalance);

        // Record transaction
        Transaction tx = new Transaction();
        tx.setFromUserId(userId);
        tx.setAmount(amount);
        tx.setType(TransactionType.WITHDRAW);
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setDescription("Withdrew money from wallet");
        transactionDao.save(tx);

        LoggerUtil.logWalletUpdate(userId, oldBalance.toString(), newBalance.toString(), "WITHDRAW");
    }

    @Override
    public void deleteWallet(Long walletId) {
        if (walletId == null) {
            throw new IllegalArgumentException("WalletId cannot be null");
        }
        walletDao.deleteWallet(walletId);
    }

    @Override
    public void setWalletActive(Long walletId, boolean active) {
        if (walletId == null) {
            throw new IllegalArgumentException("WalletId cannot be null");
        }
        walletDao.setActive(walletId, active);
    }
}

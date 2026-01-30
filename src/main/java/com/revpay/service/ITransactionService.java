package com.revpay.service;

import com.revpay.exception.InsufficientBalanceException;
import com.revpay.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service interface for Transaction operations.
 */
public interface ITransactionService {

    void createTransaction(Transaction transaction);

    List<Transaction> getTransactionsByUserId(Long userId);

    /**
     * Transfers money from one user to another.
     * This is a transaction-safe operation with proper rollback.
     */
    Transaction transferMoney(Long fromUserId, String recipientInfo, BigDecimal amount, String description)
            throws InsufficientBalanceException;
}

package com.revpay.service;

import com.revpay.model.Wallet;

import java.math.BigDecimal;

/**
 * Service interface for Wallet operations.
 */
public interface IWalletService {

    void createWallet(Wallet wallet);

    Wallet getWalletByUserId(Long userId);

    void updateWalletBalance(Long walletId, BigDecimal balance);

    void addMoney(Long userId, BigDecimal amount);

    void withdrawMoney(Long userId, BigDecimal amount) throws Exception;

    void deleteWallet(Long walletId);

    void setWalletActive(Long walletId, boolean active);
}

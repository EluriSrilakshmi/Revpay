package com.revpay.dao;

import com.revpay.model.Wallet;

import java.math.BigDecimal;

/**
 * DAO interface for Wallet entity.
 */
public interface IWalletDao {

    void save(Wallet wallet);

    Wallet findByUserId(Long userId);

    void updateBalance(Long walletId, BigDecimal balance);

    void deleteWallet(Long walletId);

    void setActive(Long walletId, boolean active);
}

package com.revpay.dao;

import com.revpay.model.Transaction;
import java.util.List;

public interface ITransactionDao {

    void save(Transaction transaction);

    List<Transaction> findByUserId(Long userId);
}

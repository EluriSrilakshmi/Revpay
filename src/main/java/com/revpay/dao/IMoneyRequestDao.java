package com.revpay.dao;

import com.revpay.model.MoneyRequest;
import java.util.List;

public interface IMoneyRequestDao {

    void save(MoneyRequest request);

    MoneyRequest findById(Long requestId);

    List<MoneyRequest> findByUserId(Long userId);

    void updateStatus(Long requestId, String status);

    void deleteById(Long requestId);
}

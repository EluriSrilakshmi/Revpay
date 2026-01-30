package com.revpay.service;

import com.revpay.enums.RequestStatus;
import com.revpay.model.MoneyRequest;

import java.util.List;

public interface IMoneyRequestService {

    void createRequest(MoneyRequest request);

    MoneyRequest getById(Long requestId);

    List<MoneyRequest> getByUserId(Long userId); // sent or received

    void updateRequestStatus(Long requestId, RequestStatus status);

    void deleteRequest(Long requestId);
}

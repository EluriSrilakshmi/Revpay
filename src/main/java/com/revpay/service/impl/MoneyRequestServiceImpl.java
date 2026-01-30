package com.revpay.service.impl;

import com.revpay.dao.IMoneyRequestDao;
import com.revpay.dao.impl.MoneyRequestDaoImpl;
import com.revpay.enums.RequestStatus;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.MoneyRequest;
import com.revpay.service.IMoneyRequestService;
import com.revpay.util.LoggerUtil;
import com.revpay.util.ValidationUtil;

import java.util.List;

/**
 * Service implementation for MoneyRequest operations.
 */
public class MoneyRequestServiceImpl implements IMoneyRequestService {

    private final IMoneyRequestDao moneyRequestDao = new MoneyRequestDaoImpl();

    @Override
    public void createRequest(MoneyRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("MoneyRequest data cannot be null");
        }

        validateRequest(request);

        request.setStatus(RequestStatus.PENDING);

        moneyRequestDao.save(request);
        LoggerUtil.info("Money request created: id={}, from={}, to={}, amount={}",
                request.getRequestId(), request.getFromUserId(), request.getToUserId(), request.getAmount());
    }

    @Override
    public MoneyRequest getById(Long requestId) {
        if (requestId == null) {
            throw new IllegalArgumentException("Request ID cannot be null");
        }
        MoneyRequest request = moneyRequestDao.findById(requestId);
        if (request == null) {
            throw new ResourceNotFoundException("Money request not found with ID: " + requestId);
        }
        return request;
    }

    @Override
    public List<MoneyRequest> getByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return moneyRequestDao.findByUserId(userId);
    }

    @Override
    public void updateRequestStatus(Long requestId, RequestStatus status) {
        if (requestId == null || status == null) {
            throw new IllegalArgumentException("Request ID and status are required");
        }

        // Ensure request exists
        getById(requestId);

        moneyRequestDao.updateStatus(requestId, status.name());
        LoggerUtil.info("Money request status updated: id={}, status={}", requestId, status);
    }

    @Override
    public void deleteRequest(Long requestId) {
        if (requestId == null) {
            throw new IllegalArgumentException("Request ID cannot be null");
        }

        // Ensure request exists
        getById(requestId);

        moneyRequestDao.deleteById(requestId);
        LoggerUtil.info("Money request deleted: id={}", requestId);
    }

    private void validateRequest(MoneyRequest r) {
        if (r.getFromUserId() == null || r.getToUserId() == null) {
            throw new IllegalArgumentException("Sender and Receiver IDs are required");
        }
        if (r.getFromUserId().equals(r.getToUserId())) {
            throw new IllegalArgumentException("Sender and Receiver cannot be the same user");
        }
        if (!ValidationUtil.isValidAmount(r.getAmount())) {
            throw new IllegalArgumentException("Valid request amount is required");
        }
    }
}

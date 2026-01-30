package com.revpay.service.impl;

import com.revpay.dao.IPaymentMethodDao;
import com.revpay.dao.impl.PaymentMethodDaoImpl;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.PaymentMethod;
import com.revpay.service.IPaymentMethodService;
import com.revpay.util.EncryptionUtil;
import com.revpay.util.LoggerUtil;
import com.revpay.util.ValidationUtil;

import java.util.List;

/**
 * Service implementation for PaymentMethod operations.
 */
public class PaymentMethodServiceImpl implements IPaymentMethodService {

    private final IPaymentMethodDao paymentMethodDao = new PaymentMethodDaoImpl();

    @Override
    public void addPaymentMethod(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("PaymentMethod data cannot be null");
        }

        validatePaymentMethod(method);

        // Encrypt details if not already encrypted
        if (ValidationUtil.isValidString(method.getEncryptedDetails()) &&
                !isProbablyEncrypted(method.getEncryptedDetails())) {
            method.setEncryptedDetails(EncryptionUtil.encrypt(method.getEncryptedDetails()));
        }

        paymentMethodDao.save(method);
        LoggerUtil.info("Payment method added: id={}, type={}", method.getPaymentMethodId(), method.getPaymentType());
    }

    @Override
    public PaymentMethod getById(Long methodId) {
        if (methodId == null) {
            throw new IllegalArgumentException("PaymentMethod ID cannot be null");
        }
        PaymentMethod method = paymentMethodDao.findById(methodId);
        if (method == null) {
            throw new ResourceNotFoundException("Payment method not found with ID: " + methodId);
        }
        return method;
    }

    @Override
    public List<PaymentMethod> getByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return paymentMethodDao.findByUserId(userId);
    }

    @Override
    public void updatePaymentMethod(PaymentMethod method) {
        if (method == null || method.getPaymentMethodId() == null) {
            throw new IllegalArgumentException("PaymentMethod data and ID are required");
        }

        validatePaymentMethod(method);

        // Ensure it exists
        getById(method.getPaymentMethodId());

        // Re-encrypt if it's plain text
        if (ValidationUtil.isValidString(method.getEncryptedDetails()) &&
                !isProbablyEncrypted(method.getEncryptedDetails())) {
            method.setEncryptedDetails(EncryptionUtil.encrypt(method.getEncryptedDetails()));
        }

        paymentMethodDao.update(method);
        LoggerUtil.info("Payment method updated: id={}", method.getPaymentMethodId());
    }

    @Override
    public void deletePaymentMethod(Long methodId) {
        if (methodId == null) {
            throw new IllegalArgumentException("PaymentMethod ID cannot be null");
        }

        // Ensure it exists
        getById(methodId);

        paymentMethodDao.deleteById(methodId);
        LoggerUtil.info("Payment method deleted: id={}", methodId);
    }

    @Override
    public void setDefaultPaymentMethod(Long userId, Long methodId) {
        if (userId == null || methodId == null) {
            throw new IllegalArgumentException("User ID and Method ID are required");
        }

        // Ensure method exists and belongs to user
        PaymentMethod method = getById(methodId);
        if (!method.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Payment method does not belong to the user");
        }

        paymentMethodDao.setDefault(userId, methodId);
        LoggerUtil.info("Default payment method set: userId={}, methodId={}", userId, methodId);
    }

    private void validatePaymentMethod(PaymentMethod pm) {
        if (pm.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (pm.getPaymentType() == null) {
            throw new IllegalArgumentException("Payment type is required");
        }
        if (!ValidationUtil.isValidString(pm.getEncryptedDetails())) {
            throw new IllegalArgumentException("Payment details are required");
        }
    }

    private boolean isProbablyEncrypted(String details) {
        // Basic heuristic for Base64 (likely encrypted output)
        return details.length() > 40 && (details.endsWith("=") || details.length() % 4 == 0);
    }
}

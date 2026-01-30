package com.revpay.service;

import com.revpay.model.PaymentMethod;

import java.util.List;

public interface IPaymentMethodService {

    void addPaymentMethod(PaymentMethod method);

    PaymentMethod getById(Long methodId);

    List<PaymentMethod> getByUserId(Long userId);

    void updatePaymentMethod(PaymentMethod method);

    void deletePaymentMethod(Long methodId);

    void setDefaultPaymentMethod(Long userId, Long methodId);
}

package com.revpay.dao;

import com.revpay.model.PaymentMethod;
import java.util.List;
import java.util.Optional;

/**
 * Interface for PaymentMethod DAO.
 */
public interface IPaymentMethodDao {

    void save(PaymentMethod method);

    PaymentMethod findById(Long methodId);

    List<PaymentMethod> findByUserId(Long userId);

    Optional<PaymentMethod> findDefaultByUserId(Long userId);

    void update(PaymentMethod method);

    void setDefault(Long userId, Long paymentMethodId);

    void deleteById(Long paymentMethodId);

    boolean existsById(Long paymentMethodId);
}

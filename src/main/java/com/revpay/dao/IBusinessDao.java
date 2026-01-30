package com.revpay.dao;

import com.revpay.model.Business;

/**
 * Interface for Business DAO.
 */
public interface IBusinessDao {

    void save(Business business);

    Business findById(Long businessId);

    Business findByUserId(Long userId);

    void update(Business business);

    void deleteById(Long businessId);

    boolean isVerified(Long businessId);

    java.util.List<Business> findAll();
}

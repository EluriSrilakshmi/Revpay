package com.revpay.service;

import com.revpay.model.Business;

/**
 * Interface for Business service.
 */
public interface IBusinessService {

    void createBusiness(Business business);

    Business getById(Long businessId);

    Business getByUserId(Long userId);

    void updateBusiness(Business business);

    void deleteBusiness(Long businessId);

    boolean isVerified(Long businessId);

    java.util.List<Business> getAllBusinesses();
}

package com.revpay.service.impl;

import com.revpay.dao.IBusinessDao;
import com.revpay.dao.impl.BusinessDaoImpl;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.Business;
import com.revpay.service.IBusinessService;
import com.revpay.util.LoggerUtil;
import com.revpay.util.ValidationUtil;

/**
 * Service implementation for Business operations.
 */
public class BusinessServiceImpl implements IBusinessService {

    private final IBusinessDao businessDao = new BusinessDaoImpl();

    @Override
    public void createBusiness(Business business) {
        if (business == null) {
            throw new IllegalArgumentException("Business data cannot be null");
        }

        validateBusiness(business);

        business.setVerified(false); // Default to unverified

        businessDao.save(business);
        LoggerUtil.info("Business created: businessId={}, userId={}", business.getBusinessId(), business.getUserId());
    }

    @Override
    public Business getById(Long businessId) {
        if (businessId == null) {
            throw new IllegalArgumentException("Business ID cannot be null");
        }
        Business business = businessDao.findById(businessId);
        if (business == null) {
            throw new ResourceNotFoundException("Business not found with ID: " + businessId);
        }
        return business;
    }

    @Override
    public Business getByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        Business business = businessDao.findByUserId(userId);
        if (business == null) {
            throw new ResourceNotFoundException("Business not found for User ID: " + userId);
        }
        return business;
    }

    @Override
    public void updateBusiness(Business business) {
        if (business == null || business.getBusinessId() == null) {
            throw new IllegalArgumentException("Business data and ID are required for update");
        }

        validateBusiness(business);

        businessDao.update(business);
        LoggerUtil.info("Business updated: businessId={}", business.getBusinessId());
    }

    @Override
    public void deleteBusiness(Long businessId) {
        if (businessId == null) {
            throw new IllegalArgumentException("Business ID cannot be null");
        }
        businessDao.deleteById(businessId);
        LoggerUtil.info("Business deleted: businessId={}", businessId);
    }

    @Override
    public boolean isVerified(Long businessId) {
        if (businessId == null) {
            return false;
        }
        return businessDao.isVerified(businessId);
    }

    @Override
    public java.util.List<Business> getAllBusinesses() {
        return businessDao.findAll();
    }

    private void validateBusiness(Business b) {
        if (!ValidationUtil.isValidString(b.getBusinessName())) {
            throw new IllegalArgumentException("Business name is required");
        }
        if (!ValidationUtil.isValidString(b.getBusinessType())) {
            throw new IllegalArgumentException("Business type is required");
        }
        if (b.getUserId() == null) {
            throw new IllegalArgumentException("Associated User ID is required");
        }
    }
}

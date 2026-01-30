package com.revpay.service.impl;

import com.revpay.dao.ILoanApplicationDao;
import com.revpay.dao.impl.LoanApplicationDaoImpl;
import com.revpay.enums.LoanStatus;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.LoanApplication;
import com.revpay.service.ILoanApplicationService;
import com.revpay.util.LoggerUtil;
import com.revpay.util.ValidationUtil;

import java.sql.Timestamp;
import java.util.List;

/**
 * Service implementation for LoanApplication operations.
 */
public class LoanApplicationServiceImpl implements ILoanApplicationService {

    private final ILoanApplicationDao loanApplicationDao;

    public LoanApplicationServiceImpl() {
        this.loanApplicationDao = new LoanApplicationDaoImpl();
    }

    @Override
    public void createLoanApplication(LoanApplication loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Loan application data cannot be null");
        }

        validateLoan(loan);

        loan.setStatus(LoanStatus.PENDING);

        loanApplicationDao.save(loan);
        LoggerUtil.info("Loan application created: id={}, businessId={}, amount={}",
                loan.getLoanId(), loan.getBusinessId(), loan.getAmount());
    }

    @Override
    public LoanApplication getById(Long loanId) {
        if (loanId == null) {
            throw new IllegalArgumentException("Loan ID cannot be null");
        }
        LoanApplication loan = loanApplicationDao.findById(loanId);
        if (loan == null) {
            throw new ResourceNotFoundException("Loan application not found with ID: " + loanId);
        }
        return loan;
    }

    @Override
    public List<LoanApplication> getByBusinessId(Long businessId) {
        if (businessId == null) {
            throw new IllegalArgumentException("Business ID cannot be null");
        }
        return loanApplicationDao.findByBusinessId(businessId);
    }

    @Override
    public void updateLoanStatus(Long loanId, LoanStatus status) {
        if (loanId == null || status == null) {
            throw new IllegalArgumentException("Loan ID and status are required");
        }

        // Ensure loan exists
        getById(loanId);

        loanApplicationDao.updateStatus(loanId, status);
        LoggerUtil.info("Loan status updated: id={}, status={}", loanId, status);
    }

    private void validateLoan(LoanApplication l) {
        if (l.getBusinessId() == null) {
            throw new IllegalArgumentException("Business ID is required");
        }
        if (!ValidationUtil.isValidAmount(l.getAmount())) {
            throw new IllegalArgumentException("Valid loan amount is required");
        }
        if (!ValidationUtil.isValidString(l.getPurpose())) {
            throw new IllegalArgumentException("Loan purpose is required");
        }
    }
}

package com.revpay.service;

import com.revpay.enums.LoanStatus;
import com.revpay.model.LoanApplication;

import java.util.List;

public interface ILoanApplicationService {

    void createLoanApplication(LoanApplication loan);

    LoanApplication getById(Long loanId);

    List<LoanApplication> getByBusinessId(Long businessId);

    void updateLoanStatus(Long loanId, LoanStatus status);
}

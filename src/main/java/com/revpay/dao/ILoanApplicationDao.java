package com.revpay.dao;

import com.revpay.enums.LoanStatus;
import com.revpay.model.LoanApplication;
import java.util.List;

public interface ILoanApplicationDao {

    void save(LoanApplication loan);

    LoanApplication findById(Long loanId);
    List<LoanApplication> findByBusinessId(Long businessId);

    void updateStatus(Long loanId, LoanStatus status);
}

package com.revpay.dao.impl;

import com.revpay.dao.ILoanApplicationDao;
import com.revpay.enums.LoanStatus;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.LoanApplication;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO implementation for LoanApplication entity.
 */
public class LoanApplicationDaoImpl implements ILoanApplicationDao {

    private static final String INSERT_SQL = """
            INSERT INTO loan_applications (loan_id, business_id, amount, interest_rate, purpose, status)
            VALUES (loan_applications_seq.NEXTVAL, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_ID = """
            SELECT loan_id, business_id, amount, interest_rate, purpose, status, created_at, reviewed_at
            FROM loan_applications WHERE loan_id = ?
            """;

    private static final String SELECT_BY_BUSINESS_ID = """
            SELECT loan_id, business_id, amount, interest_rate, purpose, status, created_at, reviewed_at
            FROM loan_applications WHERE business_id = ? ORDER BY created_at DESC
            """;

    private static final String UPDATE_STATUS = """
            UPDATE loan_applications SET status = ?, reviewed_at = ?, updated_at = SYSTIMESTAMP
            WHERE loan_id = ?
            """;

    @Override
    public void save(LoanApplication loan) {
        LoggerUtil.logDaoOperation("LoanApplicationDao", "save", "Saving loan for business: " + loan.getBusinessId());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL, new String[] { "LOAN_ID" })) {

            ps.setLong(1, loan.getBusinessId());
            ps.setBigDecimal(2, loan.getAmount());
            ps.setBigDecimal(3, loan.getInterestRate());
            ps.setString(4, loan.getPurpose());
            ps.setString(5, loan.getStatus().name());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        loan.setLoanId(rs.getLong(1));
                    }
                }
            }
            LoggerUtil.info("Loan application saved: loanId={}, amount={}", loan.getLoanId(), loan.getAmount());
        } catch (SQLException e) {
            LoggerUtil.logDaoError("LoanApplicationDao", "save", e);
            throw new DatabaseOperationException("Failed to save loan application", e);
        }
    }

    @Override
    public LoanApplication findById(Long loanId) {
        LoggerUtil.logDaoOperation("LoanApplicationDao", "findById", "Finding loan ID: " + loanId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {

            ps.setLong(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToLoanApplication(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("LoanApplicationDao", "findById", e);
            throw new DatabaseOperationException("Failed to find loan: " + loanId, e);
        }
        return null;
    }

    @Override
    public List<LoanApplication> findByBusinessId(Long businessId) {
        LoggerUtil.logDaoOperation("LoanApplicationDao", "findByBusinessId",
                "Finding loans for business: " + businessId);
        List<LoanApplication> loans = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_BUSINESS_ID)) {

            ps.setLong(1, businessId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapRowToLoanApplication(rs));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("LoanApplicationDao", "findByBusinessId", e);
            throw new DatabaseOperationException("Failed to find loans for business: " + businessId, e);
        }
        return loans;
    }

    @Override
    public void updateStatus(Long loanId, LoanStatus status) {
        LoggerUtil.logDaoOperation("LoanApplicationDao", "updateStatus",
                "Updating status: " + loanId + " to " + status);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_STATUS)) {

            ps.setString(1, status.name());
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis())); // Set reviewed_at
            ps.setLong(3, loanId);

            ps.executeUpdate();
            LoggerUtil.info("Loan status updated: loanId={}, status={}", loanId, status);
        } catch (SQLException e) {
            LoggerUtil.logDaoError("LoanApplicationDao", "updateStatus", e);
            throw new DatabaseOperationException("Failed to update status for loan: " + loanId, e);
        }
    }

    private LoanApplication mapRowToLoanApplication(ResultSet rs) throws SQLException {
        LoanApplication loan = new LoanApplication();
        loan.setLoanId(rs.getLong("loan_id"));
        loan.setBusinessId(rs.getLong("business_id"));
        loan.setAmount(rs.getBigDecimal("amount"));
        loan.setInterestRate(rs.getBigDecimal("interest_rate"));
        loan.setPurpose(rs.getString("purpose"));
        loan.setStatus(LoanStatus.valueOf(rs.getString("status")));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
            loan.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp reviewedAt = rs.getTimestamp("reviewed_at");
        if (reviewedAt != null)
            loan.setReviewedAt(reviewedAt.toLocalDateTime());

        return loan;
    }
}

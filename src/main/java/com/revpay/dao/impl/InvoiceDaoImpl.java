package com.revpay.dao.impl;

import com.revpay.dao.IInvoiceDao;
import com.revpay.enums.InvoiceStatus;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.Invoice;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO implementation for Invoice entity.
 */
public class InvoiceDaoImpl implements IInvoiceDao {

    private static final String INSERT_SQL = """
            INSERT INTO invoices (invoice_id, business_id, customer_name, customer_email, amount, status, due_date, description)
            VALUES (invoices_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_ID = """
            SELECT invoice_id, business_id, customer_name, customer_email, amount, status, due_date, description, created_at, paid_at
            FROM invoices WHERE invoice_id = ?
            """;

    private static final String SELECT_BY_BUSINESS_ID = """
            SELECT invoice_id, business_id, customer_name, customer_email, amount, status, due_date, description, created_at, paid_at
            FROM invoices WHERE business_id = ? ORDER BY created_at DESC
            """;

    private static final String SELECT_UNPAID_BY_BUSINESS = """
            SELECT invoice_id, business_id, customer_name, customer_email, amount, status, due_date, description, created_at, paid_at
            FROM invoices WHERE business_id = ? AND status IN ('PENDING', 'OVERDUE')
            """;

    private static final String UPDATE_STATUS = """
            UPDATE invoices SET status = ?, paid_at = ? WHERE invoice_id = ?
            """;

    private static final String DELETE_SQL = "DELETE FROM invoices WHERE invoice_id = ?";

    @Override
    public void save(Invoice invoice) {
        LoggerUtil.logDaoOperation("InvoiceDao", "save", "Saving invoice for: " + invoice.getCustomerName());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL, new String[] { "INVOICE_ID" })) {

            ps.setLong(1, invoice.getBusinessId());
            ps.setString(2, invoice.getCustomerName());
            ps.setString(3, invoice.getCustomerEmail());
            ps.setBigDecimal(4, invoice.getAmount());
            ps.setString(5, invoice.getStatus().name());
            ps.setDate(6, Date.valueOf(invoice.getDueDate()));
            ps.setString(7, invoice.getDescription());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        invoice.setInvoiceId(rs.getLong(1));
                    }
                }
            }
            LoggerUtil.info("Invoice saved: invoiceId={}, amount={}", invoice.getInvoiceId(), invoice.getAmount());
        } catch (SQLException e) {
            LoggerUtil.logDaoError("InvoiceDao", "save", e);
            throw new DatabaseOperationException("Failed to save invoice", e);
        }
    }

    @Override
    public Invoice findById(Long invoiceId) {
        LoggerUtil.logDaoOperation("InvoiceDao", "findById", "Finding invoice ID: " + invoiceId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {

            ps.setLong(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToInvoice(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("InvoiceDao", "findById", e);
            throw new DatabaseOperationException("Failed to find invoice: " + invoiceId, e);
        }
        return null;
    }

    @Override
    public List<Invoice> findByBusinessId(Long businessId) {
        LoggerUtil.logDaoOperation("InvoiceDao", "findByBusinessId", "Finding invoices for business: " + businessId);
        List<Invoice> invoices = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_BUSINESS_ID)) {

            ps.setLong(1, businessId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    invoices.add(mapRowToInvoice(rs));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("InvoiceDao", "findByBusinessId", e);
            throw new DatabaseOperationException("Failed to find invoices for business: " + businessId, e);
        }
        return invoices;
    }

    @Override
    public void updateStatus(Long invoiceId, InvoiceStatus status) {
        LoggerUtil.logDaoOperation("InvoiceDao", "updateStatus", "Updating status: " + invoiceId + " to " + status);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_STATUS)) {

            ps.setString(1, status.name());
            if (status == InvoiceStatus.PAID) {
                ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            } else {
                ps.setNull(2, Types.TIMESTAMP);
            }
            ps.setLong(3, invoiceId);

            ps.executeUpdate();
            LoggerUtil.info("Invoice status updated: invoiceId={}, status={}", invoiceId, status);
        } catch (SQLException e) {
            LoggerUtil.logDaoError("InvoiceDao", "updateStatus", e);
            throw new DatabaseOperationException("Failed to update status for invoice: " + invoiceId, e);
        }
    }

    @Override
    public void deleteById(Long invoiceId) {
        LoggerUtil.logDaoOperation("InvoiceDao", "deleteById", "Deleting invoice: " + invoiceId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setLong(1, invoiceId);
            ps.executeUpdate();
            LoggerUtil.info("Invoice deleted: invoiceId={}", invoiceId);
        } catch (SQLException e) {
            LoggerUtil.logDaoError("InvoiceDao", "deleteById", e);
            throw new DatabaseOperationException("Failed to delete invoice: " + invoiceId, e);
        }
    }

    @Override
    public List<Invoice> findUnpaidInvoices(Long businessId) {
        LoggerUtil.logDaoOperation("InvoiceDao", "findUnpaidInvoices", "Finding unpaid invoices for: " + businessId);
        List<Invoice> invoices = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_UNPAID_BY_BUSINESS)) {

            ps.setLong(1, businessId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    invoices.add(mapRowToInvoice(rs));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("InvoiceDao", "findUnpaidInvoices", e);
            throw new DatabaseOperationException("Failed to find unpaid invoices", e);
        }
        return invoices;
    }

    private Invoice mapRowToInvoice(ResultSet rs) throws SQLException {
        Invoice i = new Invoice();
        i.setInvoiceId(rs.getLong("invoice_id"));
        i.setBusinessId(rs.getLong("business_id"));
        i.setCustomerName(rs.getString("customer_name"));
        i.setCustomerEmail(rs.getString("customer_email"));
        i.setAmount(rs.getBigDecimal("amount"));
        i.setStatus(InvoiceStatus.valueOf(rs.getString("status")));
        i.setDueDate(rs.getDate("due_date").toLocalDate());
        i.setDescription(rs.getString("description"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
            i.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp paidAt = rs.getTimestamp("paid_at");
        if (paidAt != null)
            i.setPaidAt(paidAt.toLocalDateTime());

        return i;
    }
}

package com.revpay.service.impl;

import com.revpay.dao.IInvoiceDao;
import com.revpay.dao.impl.InvoiceDaoImpl;
import com.revpay.enums.InvoiceStatus;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.Invoice;
import com.revpay.service.IInvoiceService;
import com.revpay.util.LoggerUtil;
import com.revpay.util.ValidationUtil;

import java.util.List;

/**
 * Service implementation for Invoice operations.
 */
public class InvoiceServiceImpl implements IInvoiceService {

    private final IInvoiceDao invoiceDao = new InvoiceDaoImpl();

    @Override
    public void createInvoice(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice data cannot be null");
        }

        validateInvoice(invoice);

        if (invoice.getStatus() == null) {
            invoice.setStatus(InvoiceStatus.PENDING);
        }

        invoiceDao.save(invoice);
        LoggerUtil.info("Invoice created: invoiceId={}, businessId={}, amount={}",
                invoice.getInvoiceId(), invoice.getBusinessId(), invoice.getAmount());
    }

    @Override
    public Invoice getInvoiceById(Long invoiceId) {
        if (invoiceId == null) {
            throw new IllegalArgumentException("Invoice ID cannot be null");
        }
        Invoice invoice = invoiceDao.findById(invoiceId);
        if (invoice == null) {
            throw new ResourceNotFoundException("Invoice not found with ID: " + invoiceId);
        }
        return invoice;
    }

    @Override
    public List<Invoice> getInvoicesByBusinessId(Long businessId) {
        if (businessId == null) {
            throw new IllegalArgumentException("Business ID cannot be null");
        }
        return invoiceDao.findByBusinessId(businessId);
    }

    @Override
    public void updateInvoiceStatus(Long invoiceId, InvoiceStatus status) {
        if (invoiceId == null || status == null) {
            throw new IllegalArgumentException("Invoice ID and status are required");
        }

        // Ensure invoice exists
        getInvoiceById(invoiceId);

        invoiceDao.updateStatus(invoiceId, status);
        LoggerUtil.info("Invoice status updated: invoiceId={}, status={}", invoiceId, status);
    }

    @Override
    public void deleteInvoice(Long invoiceId) {
        if (invoiceId == null) {
            throw new IllegalArgumentException("Invoice ID cannot be null");
        }

        // Ensure invoice exists
        getInvoiceById(invoiceId);

        invoiceDao.deleteById(invoiceId);
        LoggerUtil.info("Invoice deleted: invoiceId={}", invoiceId);
    }

    @Override
    public List<Invoice> getUnpaidInvoices(Long businessId) {
        if (businessId == null) {
            throw new IllegalArgumentException("Business ID cannot be null");
        }
        return invoiceDao.findUnpaidInvoices(businessId);
    }

    private void validateInvoice(Invoice i) {
        if (i.getBusinessId() == null) {
            throw new IllegalArgumentException("Business ID is required for invoice");
        }
        if (!ValidationUtil.isValidString(i.getCustomerName())) {
            throw new IllegalArgumentException("Customer name is required");
        }
        if (!ValidationUtil.isValidAmount(i.getAmount())) {
            throw new IllegalArgumentException("Valid invoice amount is required");
        }
        if (i.getDueDate() == null) {
            throw new IllegalArgumentException("Due date is required");
        }
    }
}

package com.revpay.dao;

import com.revpay.model.Invoice;
import com.revpay.enums.InvoiceStatus;
import java.util.List;

public interface IInvoiceDao {

    void save(Invoice invoice);

    Invoice findById(Long invoiceId);

    List<Invoice> findByBusinessId(Long businessId);

    void updateStatus(Long invoiceId, InvoiceStatus status);

    void deleteById(Long invoiceId);

    List<Invoice> findUnpaidInvoices(Long businessId);
}

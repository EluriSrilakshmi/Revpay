package com.revpay.service;


import com.revpay.enums.InvoiceStatus;
import com.revpay.model.Invoice;

import java.util.List;

public interface IInvoiceService {

    void createInvoice(Invoice invoice);

    Invoice getInvoiceById(Long invoiceId);

    List<Invoice> getInvoicesByBusinessId(Long businessId);

    void updateInvoiceStatus(Long invoiceId, InvoiceStatus status);

    void deleteInvoice(Long invoiceId);

    List<Invoice> getUnpaidInvoices(Long businessId);
}

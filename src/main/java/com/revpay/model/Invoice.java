package com.revpay.model;

import com.revpay.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Invoice model for business invoices.
 * Uses BigDecimal for precise monetary calculations.
 */
public class Invoice {
    private Long invoiceId;
    private Long businessId;
    private String customerName;
    private String customerEmail;
    private BigDecimal amount;
    private InvoiceStatus status;
    private LocalDate dueDate;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    public Invoice() {
    }

    // Getters
    public Long getInvoiceId() {
        return invoiceId;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    // Setters
    public void setInvoiceId(Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    @Override
    public String toString() {
        return "Invoice{" +
                "invoiceId=" + invoiceId +
                ", businessId=" + businessId +
                ", customerName='" + customerName + '\'' +
                ", amount=" + amount +
                ", status=" + status +
                ", dueDate=" + dueDate +
                '}';
    }
}

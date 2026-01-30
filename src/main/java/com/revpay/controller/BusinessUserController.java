package com.revpay.controller;

import com.revpay.enums.InvoiceStatus;
import com.revpay.enums.LoanStatus;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.Business;
import com.revpay.model.Invoice;
import com.revpay.model.LoanApplication;
import com.revpay.model.User;
import com.revpay.service.IBusinessService;
import com.revpay.service.IInvoiceService;
import com.revpay.service.ILoanApplicationService;
import com.revpay.service.impl.BusinessServiceImpl;
import com.revpay.service.impl.InvoiceServiceImpl;
import com.revpay.service.impl.LoanApplicationServiceImpl;
import com.revpay.util.ConsoleUtil;
import com.revpay.util.LoggerUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller for Business user actions.
 * Extends PersonalUserController to include personal wallet features.
 */
public class BusinessUserController extends PersonalUserController {

    private final IBusinessService businessService = new BusinessServiceImpl();
    private final IInvoiceService invoiceService = new InvoiceServiceImpl();
    private final ILoanApplicationService loanService = new LoanApplicationServiceImpl();

    public void showBusinessMenu(User user) {
        Business business;
        try {
            business = businessService.getByUserId(user.getUserId());
        } catch (ResourceNotFoundException e) {
            ConsoleUtil.printInfo("Business profile not found for your account.");
            ConsoleUtil.print("Would you like to set it up now? (Y/N): ");
            String setupChoice = scanner.nextLine().trim().toUpperCase();
            if (setupChoice.equals("Y")) {
                business = completeBusinessProfile(user);
                if (business == null)
                    return;
            } else {
                return;
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Error: " + e.getMessage());
            LoggerUtil.error("Error in BusinessUserController menu", e);
            return;
        }

        int choice = -1;
        do {
            try {
                ConsoleUtil.printInfo("\n=== Business User Menu ===");
                ConsoleUtil.print("1. Personal Wallet Options (Balance, Transfer)");
                ConsoleUtil.print("2. Create Invoice");
                ConsoleUtil.print("3. View My Invoices");
                ConsoleUtil.print("4. Update Invoice Status");
                ConsoleUtil.print("5. Apply for Loan");
                ConsoleUtil.print("6. View Loan Applications");
                ConsoleUtil.print("0. Logout");
                ConsoleUtil.print("Enter choice: ");

                String input = scanner.nextLine();
                if (input.isBlank())
                    continue;
                choice = Integer.parseInt(input);

                switch (choice) {
                    case 1 -> super.showMenu(user);
                    case 2 -> createInvoice(business);
                    case 3 -> viewInvoices(business);
                    case 4 -> updateInvoiceStatus();
                    case 5 -> applyForLoan(business);
                    case 6 -> viewLoans(business);
                    case 0 -> ConsoleUtil.printInfo("Logging out...");
                    default -> ConsoleUtil.printError("Invalid option!");
                }
            } catch (NumberFormatException e) {
                ConsoleUtil.printError("Please enter a valid number.");
            } catch (Exception e) {
                ConsoleUtil.printError("Error: " + e.getMessage());
                LoggerUtil.error("Error in BusinessUserController menu", e);
            }
        } while (choice != 0);
    }

    private void createInvoice(Business business) {
        try {
            ConsoleUtil.print("Customer Name: ");
            String customerName = scanner.nextLine();
            ConsoleUtil.print("Customer Email: ");
            String customerEmail = scanner.nextLine();
            ConsoleUtil.print("Invoice amount: ");
            BigDecimal amount = new BigDecimal(scanner.nextLine());
            ConsoleUtil.print("Due Date (YYYY-MM-DD): ");
            LocalDate dueDate = LocalDate.parse(scanner.nextLine());
            ConsoleUtil.print("Description: ");
            String desc = scanner.nextLine();

            Invoice invoice = new Invoice();
            invoice.setBusinessId(business.getBusinessId());
            invoice.setCustomerName(customerName);
            invoice.setCustomerEmail(customerEmail);
            invoice.setAmount(amount);
            invoice.setDueDate(dueDate);
            invoice.setDescription(desc);
            invoice.setStatus(InvoiceStatus.PENDING);

            invoiceService.createInvoice(invoice);
            ConsoleUtil.printSuccess("Invoice created successfully with ID: " + invoice.getInvoiceId());
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to create invoice: " + e.getMessage());
        }
    }

    private void viewInvoices(Business business) {
        try {
            List<Invoice> invoices = invoiceService.getInvoicesByBusinessId(business.getBusinessId());
            if (invoices.isEmpty()) {
                ConsoleUtil.printInfo("No invoices found.");
                return;
            }
            ConsoleUtil.printInfo("=== Invoices ===");
            for (Invoice inv : invoices) {
                ConsoleUtil.print(String.format("ID: %d | Customer: %s | Amount: %s | Status: %s | Due: %s",
                        inv.getInvoiceId(), inv.getCustomerName(), inv.getAmount(), inv.getStatus(), inv.getDueDate()));
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Error fetching invoices: " + e.getMessage());
        }
    }

    private void updateInvoiceStatus() {
        try {
            ConsoleUtil.print("Enter Invoice ID to update: ");
            Long id = Long.parseLong(scanner.nextLine());
            ConsoleUtil.print("Enter new status (PENDING/PAID/OVERDUE/CANCELLED): ");
            String statusStr = scanner.nextLine().trim().toUpperCase();

            invoiceService.updateInvoiceStatus(id, InvoiceStatus.valueOf(statusStr));
            ConsoleUtil.printSuccess("Invoice status updated!");
        } catch (Exception e) {
            ConsoleUtil.printError("Update failed: " + e.getMessage());
        }
    }

    private void applyForLoan(Business business) {
        try {
            ConsoleUtil.print("Loan amount: ");
            BigDecimal amount = new BigDecimal(scanner.nextLine());
            ConsoleUtil.print("Purpose of loan: ");
            String purpose = scanner.nextLine();

            LoanApplication loan = new LoanApplication();
            loan.setBusinessId(business.getBusinessId());
            loan.setAmount(amount);
            loan.setPurpose(purpose);

            loanService.createLoanApplication(loan);
            ConsoleUtil.printSuccess("Loan application submitted successfully!");
        } catch (Exception e) {
            ConsoleUtil.printError("Loan application failed: " + e.getMessage());
        }
    }

    private void viewLoans(Business business) {
        try {
            List<LoanApplication> loans = loanService.getByBusinessId(business.getBusinessId());
            if (loans.isEmpty()) {
                ConsoleUtil.printInfo("No loan applications found.");
                return;
            }
            ConsoleUtil.printInfo("=== Loan Applications ===");
            for (LoanApplication loan : loans) {
                ConsoleUtil.print(String.format("ID: %d | Amount: %s | Status: %s | Submitted: %s",
                        loan.getLoanId(), loan.getAmount(), loan.getStatus(), loan.getCreatedAt()));
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Error fetching loans: " + e.getMessage());
        }
    }

    private Business completeBusinessProfile(User user) {
        try {
            ConsoleUtil.printInfo("\n--- Business Profile Setup ---");
            ConsoleUtil.print("Business Name: ");
            String busName = scanner.nextLine().trim();
            ConsoleUtil.print("Business Type: ");
            String busType = scanner.nextLine().trim();
            ConsoleUtil.print("Tax ID: ");
            String taxId = scanner.nextLine().trim();
            ConsoleUtil.print("Address: ");
            String address = scanner.nextLine().trim();

            Business business = new Business();
            business.setUserId(user.getUserId());
            business.setBusinessName(busName);
            business.setBusinessType(busType);
            business.setTaxId(taxId);
            business.setAddress(address);

            businessService.createBusiness(business);
            ConsoleUtil.printSuccess("Business profile created successfully!");
            return business;
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to create business profile: " + e.getMessage());
            return null;
        }
    }
}

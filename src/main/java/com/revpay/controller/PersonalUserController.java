package com.revpay.controller;

import com.revpay.exception.InsufficientBalanceException;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.Transaction;
import com.revpay.model.User;
import com.revpay.model.Wallet;
import com.revpay.service.ITransactionService;
import com.revpay.service.IWalletService;
import com.revpay.service.impl.TransactionServiceImpl;
import com.revpay.service.impl.WalletServiceImpl;
import com.revpay.util.ConsoleUtil;
import com.revpay.util.LoggerUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Controller for Personal user actions.
 */
public class PersonalUserController {

    protected final IWalletService walletService = new WalletServiceImpl();
    protected final ITransactionService transactionService = new TransactionServiceImpl();
    protected final Scanner scanner = new Scanner(System.in);

    public void showMenu(User user) {
        int choice = -1;
        do {
            try {
                ConsoleUtil.printInfo("\n=== Personal User Menu ===");
                ConsoleUtil.print("1. View Wallet Balance");
                ConsoleUtil.print("2. Add Money");
                ConsoleUtil.print("3. Withdraw Money");
                ConsoleUtil.print("4. Send Money");
                ConsoleUtil.print("5. View Transactions");
                ConsoleUtil.print("0. Back/Logout");
                ConsoleUtil.print("Enter choice: ");

                String input = scanner.nextLine();
                if (input.isBlank())
                    continue;
                choice = Integer.parseInt(input);

                switch (choice) {
                    case 1 -> viewWallet(user);
                    case 2 -> addMoney(user);
                    case 3 -> withdrawMoney(user);
                    case 4 -> sendMoney(user);
                    case 5 -> viewTransactions(user);
                    case 0 -> ConsoleUtil.printInfo("Returning...");
                    default -> ConsoleUtil.printError("Invalid option!");
                }
            } catch (NumberFormatException e) {
                ConsoleUtil.printError("Please enter a valid number.");
            } catch (Exception e) {
                ConsoleUtil.printError("An error occurred: " + e.getMessage());
                LoggerUtil.error("Error in PersonalUserController menu", e);
            }
        } while (choice != 0);
    }

    private void viewWallet(User user) {
        try {
            Wallet wallet = walletService.getWalletByUserId(user.getUserId());
            ConsoleUtil.printSuccess("Wallet Balance: " + wallet.getCurrency() + " " + wallet.getBalance());
        } catch (ResourceNotFoundException e) {
            ConsoleUtil.printError("Wallet not found!");
        }
    }

    private void addMoney(User user) {
        BigDecimal amount = readBigDecimal("Enter amount to add: ");
        if (amount == null)
            return;

        try {
            walletService.addMoney(user.getUserId(), amount);
            ConsoleUtil.printSuccess("Money added successfully!");
        } catch (IllegalArgumentException e) {
            ConsoleUtil.printError("Invalid amount: " + e.getMessage());
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to add money: " + e.getMessage());
        }
    }

    private void withdrawMoney(User user) {
        BigDecimal amount = readBigDecimal("Enter amount to withdraw: ");
        if (amount == null)
            return;

        try {
            walletService.withdrawMoney(user.getUserId(), amount);
            ConsoleUtil.printSuccess("Money withdrawn successfully!");
        } catch (InsufficientBalanceException e) {
            ConsoleUtil.printError("Insufficient balance!");
        } catch (IllegalArgumentException e) {
            ConsoleUtil.printError("Invalid amount: " + e.getMessage());
        } catch (Exception e) {
            ConsoleUtil.printError("Withdrawal failed: " + e.getMessage());
        }
    }

    private void sendMoney(User user) {
        try {
            ConsoleUtil.print("Enter recipient email or phone: ");
            String recipientInfo = scanner.nextLine();
            BigDecimal amount = readBigDecimal("Enter amount: ");
            if (amount == null)
                return;
            ConsoleUtil.print("Enter description: ");
            String description = scanner.nextLine();

            transactionService.transferMoney(user.getUserId(), recipientInfo, amount, description);
            ConsoleUtil.printSuccess("Money sent successfully!");
        } catch (ResourceNotFoundException e) {
            ConsoleUtil.printError("Recipient not found: " + e.getMessage());
        } catch (InsufficientBalanceException e) {
            ConsoleUtil.printError("Insufficient balance in your wallet!");
        } catch (IllegalArgumentException e) {
            ConsoleUtil.printError("Invalid data: " + e.getMessage());
        } catch (Exception e) {
            ConsoleUtil.printError("Transfer failed: " + e.getMessage());
        }
    }

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            try {
                ConsoleUtil.print(prompt);
                String input = scanner.nextLine();
                if (input.isBlank())
                    return null;
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                ConsoleUtil.printError("Invalid number format. Please try again.");
            }
        }
    }

    private void viewTransactions(User user) {
        try {
            List<Transaction> transactions = transactionService.getTransactionsByUserId(user.getUserId());
            if (transactions.isEmpty()) {
                ConsoleUtil.printInfo("No transactions found.");
                return;
            }
            ConsoleUtil.printInfo("=== Recent Transactions ===");
            for (Transaction tx : transactions) {
                String typePrefix = tx.getFromUserId() != null && tx.getFromUserId().equals(user.getUserId()) ? "-"
                        : "+";
                ConsoleUtil.print(String.format("ID: %d | %s%s | Type: %s | Status: %s | Date: %s",
                        tx.getTransactionId(), typePrefix, tx.getAmount(), tx.getType(), tx.getStatus(),
                        tx.getCreatedAt()));
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Could not fetch transactions: " + e.getMessage());
        }
    }
}

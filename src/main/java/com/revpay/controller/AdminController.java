package com.revpay.controller;

import com.revpay.enums.UserRole;
import com.revpay.enums.UserStatus;
import com.revpay.model.Business;
import com.revpay.model.User;
import com.revpay.service.IBusinessService;
import com.revpay.service.IUserService;
import com.revpay.service.impl.BusinessServiceImpl;
import com.revpay.service.impl.UserServiceImpl;
import com.revpay.service.impl.WalletServiceImpl;
import com.revpay.util.ConsoleUtil;
import com.revpay.util.LoggerUtil;

import java.util.List;
import java.util.Scanner;

/**
 * Controller for Admin actions.
 * Extends BusinessUserController to gain all personal and business features.
 */
public class AdminController extends BusinessUserController {

    private final IUserService userService = new UserServiceImpl();
    private final IBusinessService businessService = new BusinessServiceImpl();
    // scanner is inherited from PersonalUserController -> BusinessUserController

    public void showAdminMenu(User admin) {
        int choice = -1;
        do {
            try {
                ConsoleUtil.printInfo("\n=== Admin Management Menu ===");
                ConsoleUtil.print("1. View All Users (Personal & Business)");
                ConsoleUtil.print("2. View All Business Profiles");
                ConsoleUtil.print("3. View Detailed User Report (Unified)");
                ConsoleUtil.print("4. Manage User Status (Lock/Suspend/Activate)");
                ConsoleUtil.print("5. Verify/Unverify Business");
                ConsoleUtil.print("6. Personal Wallet Features (My Wallet)");
                ConsoleUtil.print("7. Business Features (My Business)");
                ConsoleUtil.print("0. Logout");
                ConsoleUtil.print("Enter choice: ");

                String input = scanner.nextLine();
                if (input.isBlank())
                    continue;
                choice = Integer.parseInt(input);

                switch (choice) {
                    case 1 -> viewAllUsers();
                    case 2 -> viewAllBusinesses();
                    case 3 -> viewUnifiedUserDetail();
                    case 4 -> manageUserStatus();
                    case 5 -> toggleBusinessVerification();
                    case 6 -> super.showMenu(admin);
                    case 7 -> super.showBusinessMenu(admin);
                    case 0 -> ConsoleUtil.printInfo("Logging out...");
                    default -> ConsoleUtil.printError("Invalid option!");
                }
            } catch (NumberFormatException e) {
                ConsoleUtil.printError("Please enter a valid number.");
            } catch (Exception e) {
                ConsoleUtil.printError("Admin Error: " + e.getMessage());
                LoggerUtil.error("Error in AdminController menu", e);
            }
        } while (choice != 0);
    }

    private void viewAllUsers() {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            ConsoleUtil.printInfo("No users found.");
            return;
        }
        ConsoleUtil.printInfo("=== Registered Users ===");
        System.out.printf("%-5s | %-20s | %-25s | %-12s | %-10s | %-10s%n",
                "ID", "Full Name", "Email", "Phone", "Role", "Status");
        System.out.println("-".repeat(95));
        for (User u : users) {
            System.out.printf("%-5d | %-20s | %-25s | %-12s | %-10s | %-10s%n",
                    u.getUserId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole(), u.getStatus());
        }
    }

    private void viewAllBusinesses() {
        List<Business> businesses = businessService.getAllBusinesses();
        if (businesses.isEmpty()) {
            ConsoleUtil.printInfo("No business profiles found.");
            return;
        }
        ConsoleUtil.printInfo("=== Business Profiles ===");
        System.out.printf("%-5s | %-8s | %-20s | %-15s | %-15s | %-10s%n",
                "BID", "UID", "Business Name", "Type", "Tax ID", "Verified");
        System.out.println("-".repeat(90));
        for (Business b : businesses) {
            System.out.printf("%-5d | %-8d | %-20s | %-15s | %-15s | %-10s%n",
                    b.getBusinessId(), b.getUserId(), b.getBusinessName(), b.getBusinessType(), b.getTaxId(),
                    b.isVerified() ? "YES" : "NO");
        }
    }

    private void viewUnifiedUserDetail() {
        try {
            ConsoleUtil.print("Enter User ID to see all details: ");
            Long userId = Long.parseLong(scanner.nextLine());

            User user = userService.getById(userId);
            if (user == null) {
                ConsoleUtil.printError("User not found!");
                return;
            }

            ConsoleUtil.printInfo("\n--- Unified User Report ---");
            ConsoleUtil.print("User ID: " + user.getUserId());
            ConsoleUtil.print("Full Name: " + user.getFullName());
            ConsoleUtil.print("Email: " + user.getEmail());
            ConsoleUtil.print("Phone: " + user.getPhone());
            ConsoleUtil.print("Role: " + user.getRole());
            ConsoleUtil.print("Status: " + user.getStatus());
            ConsoleUtil.print("Joined: " + user.getCreatedAt());

            // Wallet Info
            try {
                com.revpay.model.Wallet wallet = new WalletServiceImpl().getWalletByUserId(userId);
                ConsoleUtil.print("Wallet Balance: " + wallet.getCurrency() + " " + wallet.getBalance());
            } catch (Exception e) {
                ConsoleUtil.print("Wallet: Not initialized");
            }

            // Business Info if applicable
            if (user.getRole() == UserRole.BUSINESS) {
                try {
                    Business b = businessService.getByUserId(userId);
                    ConsoleUtil.print("\n--- Business Profile ---");
                    ConsoleUtil.print("Business ID: " + b.getBusinessId());
                    ConsoleUtil.print("Name: " + b.getBusinessName());
                    ConsoleUtil.print("Type: " + b.getBusinessType());
                    ConsoleUtil.print("Tax ID: " + b.getTaxId());
                    ConsoleUtil.print("Address: " + b.getAddress());
                    ConsoleUtil.print("Verified: " + (b.isVerified() ? "YES" : "NO"));
                } catch (Exception e) {
                    ConsoleUtil.print("\nBusiness Profile: Not found");
                }
            }
            ConsoleUtil.print("---------------------------\n");

        } catch (Exception e) {
            ConsoleUtil.printError("Failed to fetch user details: " + e.getMessage());
        }
    }

    private void manageUserStatus() {
        try {
            ConsoleUtil.print("Enter User ID to manage: ");
            Long userId = Long.parseLong(scanner.nextLine());

            User user = userService.getById(userId);
            if (user == null) {
                ConsoleUtil.printError("User not found!");
                return;
            }

            ConsoleUtil.printInfo("Current Status: " + user.getStatus());
            ConsoleUtil.print("Choose new status (1. ACTIVE, 2. LOCKED, 3. SUSPENDED, 0. Cancel): ");
            int sChoice = Integer.parseInt(scanner.nextLine());

            UserStatus newStatus = switch (sChoice) {
                case 1 -> UserStatus.ACTIVE;
                case 2 -> UserStatus.LOCKED;
                case 3 -> UserStatus.SUSPENDED;
                default -> null;
            };

            if (newStatus != null) {
                userService.updateStatus(userId, newStatus);
                ConsoleUtil.printSuccess("User status updated to " + newStatus);
            }
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to update status: " + e.getMessage());
        }
    }

    private void toggleBusinessVerification() {
        try {
            ConsoleUtil.print("Enter Business ID to verify/unverify: ");
            Long busId = Long.parseLong(scanner.nextLine());

            Business business = businessService.getById(busId);
            if (business == null) {
                ConsoleUtil.printError("Business not found!");
                return;
            }

            boolean current = business.isVerified();
            business.setVerified(!current);
            businessService.updateBusiness(business);

            ConsoleUtil.printSuccess("Business '" + business.getBusinessName() + "' is now "
                    + (business.isVerified() ? "VERIFIED" : "UNVERIFIED"));
        } catch (Exception e) {
            ConsoleUtil.printError("Failed to toggle verification: " + e.getMessage());
        }
    }
}

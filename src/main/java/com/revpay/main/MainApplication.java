package com.revpay.main;

import com.revpay.controller.AuthController;
import com.revpay.controller.BusinessUserController;
import com.revpay.controller.PersonalUserController;
import com.revpay.enums.UserRole;
import com.revpay.model.User;
import com.revpay.util.ConsoleUtil;

import java.util.Scanner;

public class MainApplication {

    private static final Scanner scanner = new Scanner(System.in);
    private static final AuthController authController = new AuthController();
    private static final PersonalUserController personalController = new PersonalUserController();
    private static final BusinessUserController businessController = new BusinessUserController();
    private static final com.revpay.controller.AdminController adminController = new com.revpay.controller.AdminController();

    public static void main(String[] args) {
        ConsoleUtil.printInfo("=== Welcome to RevPay ===");

        int choice;
        do {
            ConsoleUtil.printInfo("\n=== Main Menu ===");
            ConsoleUtil.print("1. Register");
            ConsoleUtil.print("2. Login");
            ConsoleUtil.print("0. Exit");
            ConsoleUtil.print("Enter choice: ");
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> handleRegistration();
                case 2 -> handleLogin();
                case 0 -> ConsoleUtil.printInfo("Exiting RevPay. Goodbye!");
                default -> ConsoleUtil.printError("Invalid choice! Try again.");
            }

        } while (choice != 0);
    }

    private static void handleRegistration() {
        User user = authController.register();
        if (user != null) {
            routeUser(user);
        }
    }

    private static void handleLogin() {
        User user = authController.login();
        if (user != null) {
            routeUser(user);
        }
    }

    // Route user to proper controller based on role
    private static void routeUser(User user) {
        if (user.getRole() == UserRole.PERSONAL) {
            personalController.showMenu(user);
        } else if (user.getRole() == UserRole.BUSINESS) {
            businessController.showBusinessMenu(user);
        } else if (user.getRole() == UserRole.ADMIN) {
            adminController.showAdminMenu(user);
        } else {
            ConsoleUtil.printError("Unknown user role!");
        }
    }
}

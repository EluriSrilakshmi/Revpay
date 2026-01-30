package com.revpay.util;

import java.math.BigDecimal;

/**
 * Utility for input validation.
 */
public class ValidationUtil {

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static boolean isValidPhone(String phone) {
        // Basic 10-digit validation or international format
        return phone != null && phone.matches("^\\d{10,15}$");
    }

    public static boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean isValidString(String str) {
        return str != null && !str.trim().isEmpty();
    }
}

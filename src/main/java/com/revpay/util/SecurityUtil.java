package com.revpay.util;

import org.mindrot.jbcrypt.BCrypt;
import java.security.SecureRandom;

/**
 * Utility class for hashing and verifying passwords and PINs.
 */
public class SecurityUtil {

    // Work factor for bcrypt hashing
    private static final int WORK_FACTOR = 12;

    /**
     * Hashes a plain text password or PIN.
     *
     * @param plainText the plain text password or PIN
     * @return hashed string
     */
    public static String hash(String plainText) {
        if (plainText == null || plainText.isBlank()) {
            throw new IllegalArgumentException("Input for hashing cannot be null or blank");
        }
        return BCrypt.hashpw(plainText, BCrypt.gensalt(WORK_FACTOR));
    }

    /**
     * Verifies a plain text password or PIN against a hashed value.
     *
     * @param plainText the plain text password or PIN
     * @param hashed    the hashed value to compare with
     * @return true if matched, false otherwise
     */
    public static boolean verifyHash(String plainText, String hashed) {
        if (plainText == null || hashed == null) {
            return false;
        }
        return BCrypt.checkpw(plainText, hashed);
    }

    // Generate a random 4-digit transaction PIN
    public static String generateRandomPin() {
        return generateRandomPin(4);
    }

    /**
     * Generates a random numeric PIN of the specified length.
     *
     * @param length the length of the PIN
     * @return random numeric string
     */
    public static String generateRandomPin(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("PIN length must be greater than 0");
        }
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}

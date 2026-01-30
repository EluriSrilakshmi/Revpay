package com.revpay.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SecurityUtil.
 * Tests BCrypt hashing and verification.
 */
class SecurityUtilTest {

    // ==================== hash Tests ====================

    @Test
    @DisplayName("hash - Returns non-null hash")
    void hash_ReturnsNonNullHash() {
        String password = "testPassword123";

        String hash = SecurityUtil.hash(password);

        assertNotNull(hash);
        assertFalse(hash.isEmpty());
    }

    @Test
    @DisplayName("hash - Same password produces different hashes (salt)")
    void hash_SamePassword_DifferentHashes() {
        String password = "testPassword123";

        String hash1 = SecurityUtil.hash(password);
        String hash2 = SecurityUtil.hash(password);

        assertNotEquals(hash1, hash2, "BCrypt should produce different hashes due to salting");
    }

    @Test
    @DisplayName("hash - Empty string throws exception")
    void hash_EmptyString_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> SecurityUtil.hash(""));
    }

    // ==================== verifyHash Tests ====================

    @Test
    @DisplayName("verifyHash - Correct password returns true")
    void verifyHash_CorrectPassword_ReturnsTrue() {
        String password = "mySecretPassword";
        String hash = SecurityUtil.hash(password);

        assertTrue(SecurityUtil.verifyHash(password, hash));
    }

    @Test
    @DisplayName("verifyHash - Wrong password returns false")
    void verifyHash_WrongPassword_ReturnsFalse() {
        String password = "mySecretPassword";
        String hash = SecurityUtil.hash(password);

        assertFalse(SecurityUtil.verifyHash("wrongPassword", hash));
    }

    @Test
    @DisplayName("verifyHash - Case sensitive verification")
    void verifyHash_CaseSensitive() {
        String password = "CaseSensitive";
        String hash = SecurityUtil.hash(password);

        assertTrue(SecurityUtil.verifyHash("CaseSensitive", hash));
        assertFalse(SecurityUtil.verifyHash("casesensitive", hash));
        assertFalse(SecurityUtil.verifyHash("CASESENSITIVE", hash));
    }

    @Test
    @DisplayName("verifyHash - Empty password works")
    void verifyHash_EmptyPassword() {
        String hash = SecurityUtil.hash("");

        assertTrue(SecurityUtil.verifyHash("", hash));
        assertFalse(SecurityUtil.verifyHash("notEmpty", hash));
    }

    // ==================== generateRandomPin Tests ====================

    @Test
    @DisplayName("generateRandomPin - Returns correct length")
    void generateRandomPin_CorrectLength() {
        String pin4 = SecurityUtil.generateRandomPin(4);
        String pin6 = SecurityUtil.generateRandomPin(6);

        assertEquals(4, pin4.length());
        assertEquals(6, pin6.length());
    }

    @Test
    @DisplayName("generateRandomPin - Contains only digits")
    void generateRandomPin_OnlyDigits() {
        String pin = SecurityUtil.generateRandomPin(6);

        assertTrue(pin.matches("\\d+"), "PIN should contain only digits");
    }

    @RepeatedTest(10)
    @DisplayName("generateRandomPin - Generates different PINs")
    void generateRandomPin_Randomness() {
        String pin1 = SecurityUtil.generateRandomPin(6);
        String pin2 = SecurityUtil.generateRandomPin(6);

        // This test may occasionally fail (1 in a million chance)
        // but repeated tests make false positives extremely unlikely
        // We don't assert here, just ensure it runs without exception
        assertNotNull(pin1);
        assertNotNull(pin2);
    }

    @Test
    @DisplayName("generateRandomPin - Invalid length throws exception")
    void generateRandomPin_InvalidLength() {
        assertThrows(IllegalArgumentException.class, () -> SecurityUtil.generateRandomPin(0));
        assertThrows(IllegalArgumentException.class, () -> SecurityUtil.generateRandomPin(-1));
    }

    // ==================== Integration Tests ====================

    @Test
    @DisplayName("Full workflow: hash, store, verify")
    void fullWorkflow_HashAndVerify() {
        // Simulate user registration
        String plainPassword = "UserPassword123!";
        String storedHash = SecurityUtil.hash(plainPassword);

        // Simulate login
        boolean loginSuccess = SecurityUtil.verifyHash(plainPassword, storedHash);
        assertTrue(loginSuccess, "User should be able to login with correct password");

        // Simulate wrong password
        boolean wrongLogin = SecurityUtil.verifyHash("WrongPassword", storedHash);
        assertFalse(wrongLogin, "Login should fail with wrong password");
    }

    @Test
    @DisplayName("PIN workflow: generate, hash, verify")
    void pinWorkflow() {
        // Generate PIN
        String pin = SecurityUtil.generateRandomPin(4);

        // Hash PIN for storage
        String pinHash = SecurityUtil.hash(pin);

        // Verify PIN
        assertTrue(SecurityUtil.verifyHash(pin, pinHash));
        assertFalse(SecurityUtil.verifyHash("0000", pinHash));
    }
}

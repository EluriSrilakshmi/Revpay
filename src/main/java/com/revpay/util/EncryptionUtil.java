package com.revpay.util;

import com.revpay.exception.DatabaseOperationException;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

/**
 * Utility for AES-256 encryption/decryption.
 * Uses CBC mode with PKCS5Padding and a random IV for each encryption.
 */
public class EncryptionUtil {

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";
    private static String secretKey;
    private static final int IV_SIZE = 16;

    static {
        try (InputStream input = EncryptionUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties prop = new Properties();
            if (input == null) {
                throw new DatabaseOperationException("Unable to find db.properties");
            }
            prop.load(input);
            secretKey = prop.getProperty("encryption.key");
            if (secretKey == null || secretKey.length() != 32) {
                throw new DatabaseOperationException("Encryption key must be 32 characters for AES-256");
            }
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to load encryption key", e);
        }
    }

    /**
     * Encrypts plain text using AES-256-CBC.
     * Prepends the IV to the ciphertext.
     */
    public static String encrypt(String plainText) {
        if (plainText == null)
            return null;
        try {
            byte[] iv = new byte[IV_SIZE];
            new SecureRandom().nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);

            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), KEY_ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // Collect IV + Ciphertext
            byte[] combined = new byte[iv.length + encryptedBytes.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encryptedBytes, 0, combined, iv.length, encryptedBytes.length);

            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            LoggerUtil.error("Encryption failed", e);
            throw new RuntimeException("Encryption failed", e);
        }
    }

    /**
     * Decrypts ciphertext that was encrypted using encrypt().
     * Extracts the IV from the beginning of the ciphertext.
     */
    public static String decrypt(String encryptedText) {
        if (encryptedText == null)
            return null;
        try {
            byte[] combined = Base64.getDecoder().decode(encryptedText);

            byte[] iv = new byte[IV_SIZE];
            System.arraycopy(combined, 0, iv, 0, iv.length);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);

            int ciphertextLen = combined.length - iv.length;
            byte[] ciphertext = new byte[ciphertextLen];
            System.arraycopy(combined, iv.length, ciphertext, 0, ciphertextLen);

            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), KEY_ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

            byte[] decryptedBytes = cipher.doFinal(ciphertext);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            LoggerUtil.error("Decryption failed", e);
            throw new RuntimeException("Decryption failed", e);
        }
    }
}

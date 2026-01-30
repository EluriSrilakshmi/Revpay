package com.revpay.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Centralized logging utility for RevPay application.
 * Provides specialized loggers for different concerns.
 */
public class LoggerUtil {

    // General application logger
    private static final Logger APP_LOGGER = LogManager.getLogger("com.revpay");

    // Security-specific logger (login, password changes, etc.)
    private static final Logger SECURITY_LOGGER = LogManager.getLogger("com.revpay.security");

    // Transaction-specific logger (money transfers, payments, etc.)
    private static final Logger TRANSACTION_LOGGER = LogManager.getLogger("com.revpay.transaction");

    private LoggerUtil() {
        // Utility class - prevent instantiation
    }

    // ==================== Application Logging ====================

    public static void info(String message) {
        APP_LOGGER.info(message);
    }

    public static void info(String message, Object... args) {
        APP_LOGGER.info(message, args);
    }

    public static void debug(String message) {
        APP_LOGGER.debug(message);
    }

    public static void debug(String message, Object... args) {
        APP_LOGGER.debug(message, args);
    }

    public static void warn(String message) {
        APP_LOGGER.warn(message);
    }

    public static void warn(String message, Object... args) {
        APP_LOGGER.warn(message, args);
    }

    public static void warn(String message, Throwable throwable) {
        APP_LOGGER.warn(message, throwable);
    }

    public static void error(String message) {
        APP_LOGGER.error(message);
    }

    public static void error(String message, Object... args) {
        APP_LOGGER.error(message, args);
    }

    public static void error(String message, Throwable throwable) {
        APP_LOGGER.error(message, throwable);
    }

    // ==================== Security Logging ====================

    public static void logLogin(Long userId, String email, boolean success) {
        if (success) {
            SECURITY_LOGGER.info("LOGIN_SUCCESS: userId={}, email={}", userId, email);
        } else {
            SECURITY_LOGGER.warn("LOGIN_FAILED: email={}", email);
        }
    }

    public static void logLogout(Long userId) {
        SECURITY_LOGGER.info("LOGOUT: userId={}", userId);
    }

    public static void logRegistration(Long userId, String email) {
        SECURITY_LOGGER.info("REGISTRATION: userId={}, email={}", userId, email);
    }

    public static void logPasswordChange(Long userId) {
        SECURITY_LOGGER.info("PASSWORD_CHANGED: userId={}", userId);
    }

    public static void logAccountLocked(Long userId, String reason) {
        SECURITY_LOGGER.warn("ACCOUNT_LOCKED: userId={}, reason={}", userId, reason);
    }

    public static void logAccountUnlocked(Long userId) {
        SECURITY_LOGGER.info("ACCOUNT_UNLOCKED: userId={}", userId);
    }

    public static void logSecurityEvent(String eventType, Long userId, String details) {
        SECURITY_LOGGER.info("SECURITY_EVENT: type={}, userId={}, details={}", eventType, userId, details);
    }

    // ==================== Transaction Logging ====================

    public static void logTransaction(Long transactionId, Long fromUserId, Long toUserId,
            String amount, String type, String status) {
        TRANSACTION_LOGGER.info("TRANSACTION: id={}, from={}, to={}, amount={}, type={}, status={}",
                transactionId, fromUserId, toUserId, amount, type, status);
    }

    public static void logWalletUpdate(Long userId, String oldBalance, String newBalance, String operation) {
        TRANSACTION_LOGGER.info("WALLET_UPDATE: userId={}, oldBalance={}, newBalance={}, operation={}",
                userId, oldBalance, newBalance, operation);
    }

    public static void logMoneyRequest(Long requestId, Long fromUserId, Long toUserId,
            String amount, String status) {
        TRANSACTION_LOGGER.info("MONEY_REQUEST: id={}, from={}, to={}, amount={}, status={}",
                requestId, fromUserId, toUserId, amount, status);
    }

    // ==================== DAO Logging ====================

    public static void logDaoOperation(String daoName, String operation, String details) {
        APP_LOGGER.debug("DAO: {}.{} - {}", daoName, operation, details);
    }

    public static void logDaoError(String daoName, String operation, Throwable error) {
        APP_LOGGER.error("DAO_ERROR: {}.{} - {}", daoName, operation, error.getMessage(), error);
    }
}

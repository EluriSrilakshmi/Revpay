package com.revpay.exception;

/**
 * Unchecked exception for database operation failures.
 * Used when the caller cannot reasonably recover from the error.
 */
public class DatabaseOperationException extends RuntimeException {

    public DatabaseOperationException(String message) {
        super(message);
    }

    public DatabaseOperationException(String message, Throwable cause) {
        super(message, cause);
    }

    public DatabaseOperationException(Throwable cause) {
        super(cause);
    }
}

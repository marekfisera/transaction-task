package com.mfisera.transaction_task.exception;

/**
 * Base class for all custom application exceptions.
 */
public abstract class AppException extends RuntimeException {
    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}

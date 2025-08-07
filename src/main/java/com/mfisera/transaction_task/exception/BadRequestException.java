package com.mfisera.transaction_task.exception;

/**
 * Thrown when client sends malformed or invalid input.
 */
public class BadRequestException extends AppException {
    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}

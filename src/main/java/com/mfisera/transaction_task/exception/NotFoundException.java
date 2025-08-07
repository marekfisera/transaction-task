package com.mfisera.transaction_task.exception;

/**
 * Generic exception for entities not found.
 */
public class NotFoundException extends AppException {
    public NotFoundException(String message) {
        super(message);
    }
}

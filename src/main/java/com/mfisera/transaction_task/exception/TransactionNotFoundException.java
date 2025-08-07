package com.mfisera.transaction_task.exception;

/**
 * Thrown when a transaction with the specified ID is not found.
 */
public class TransactionNotFoundException extends NotFoundException {
    public TransactionNotFoundException(Long id) {
        super("Transaction not found with id " + id);
    }
}

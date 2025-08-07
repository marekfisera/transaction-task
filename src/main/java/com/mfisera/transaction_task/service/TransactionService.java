package com.mfisera.transaction_task.service;

import com.mfisera.transaction_task.dto.request.TransactionSearchRequest;
import com.mfisera.transaction_task.dto.response.TransactionResponse;
import com.mfisera.transaction_task.model.Transaction;
import com.mfisera.transaction_task.service.impl.TransactionServiceImpl;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Service interface for managing transactions in the system.
 * <p>
 * Provides methods to create, retrieve, update, delete, and search transactions.
 * This interface defines the core business logic contract and is implemented by {@link TransactionServiceImpl}.
 * All methods return DTOs to ensure separation between internal entities and external representations.
 * </p>
 */
public interface TransactionService {

    /**
     * Creates a new transaction.
     *
     * <p>
     * The current timestamp is assigned to {@code createdAt} before saving.
     * Returns a response containing the created transaction with all relevant metadata.
     * </p>
     *
     * @param transaction the transaction entity to create
     * @return the created transaction as a {@link TransactionResponse}
     */
    TransactionResponse createTransaction(Transaction transaction);

    /**
     * Retrieves a single transaction by its internal ID.
     *
     * <p>
     * If the transaction is not found, throws {@link com.mfisera.transaction_task.exception.TransactionNotFoundException}.
     * </p>
     *
     * @param id the internal transaction ID
     * @return the found transaction as a {@link TransactionResponse}
     */
    TransactionResponse getTransaction(Long id);

    /**
     * Returns a list of all transactions in the system.
     *
     * <p>
     * This is a simple fetch-all operation and is not paginated.
     * Use {@link #searchTransactions(TransactionSearchRequest)} for advanced querying.
     * </p>
     *
     * @return list of all transactions as {@link TransactionResponse} objects
     */
    List<TransactionResponse> listTransactions();

    /**
     * Updates an existing transaction by ID.
     *
     * <p>
     * Only the {@code type}, {@code actor}, and {@code transactionData} fields are updatable.
     * The {@code createdAt} and {@code externalId} remain unchanged.
     * If the transaction is not found, throws {@link com.mfisera.transaction_task.exception.TransactionNotFoundException}.
     * </p>
     *
     * @param id      the ID of the transaction to update
     * @param updated the transaction entity containing updated fields
     * @return the updated transaction as a {@link TransactionResponse}
     */
    TransactionResponse updateTransaction(Long id, Transaction updated);

    /**
     * Deletes a transaction by ID.
     *
     * <p>
     * If the transaction is not found, throws {@link com.mfisera.transaction_task.exception.TransactionNotFoundException}.
     * </p>
     *
     * @param id the ID of the transaction to delete
     */
    void deleteTransaction(Long id);

    /**
     * Searches transactions using filters, pagination, and sorting.
     *
     * <p>
     * Supports filtering by {@code actor}, {@code type}, {@code externalId}, and creation date range.
     * Pagination is handled via {@code page} and {@code size}, and results can be sorted by any supported field.
     * </p>
     *
     * @param request the search criteria including filters, pagination, and sorting
     * @return paginated and sorted result of matching transactions as {@link TransactionResponse}
     */
    Page<TransactionResponse> searchTransactions(TransactionSearchRequest request);

}

package com.mfisera.transaction_task.controller;

import com.mfisera.transaction_task.dto.request.TransactionCreateRequest;
import com.mfisera.transaction_task.dto.request.TransactionSearchRequest;
import com.mfisera.transaction_task.dto.request.TransactionUpdateRequest;
import com.mfisera.transaction_task.dto.response.TransactionResponse;
import com.mfisera.transaction_task.mapper.TransactionMapper;
import com.mfisera.transaction_task.model.Transaction;
import com.mfisera.transaction_task.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing {@link Transaction} entities.
 * <p>
 * Provides endpoints for creating, retrieving, updating, deleting,
 * and searching transactions.
 * </p>
 *
 * <p>Version: v1</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionMapper transactionMapper;

    /**
     * Creates a new transaction.
     *
     * @param request the transaction creation request containing type, actor, and optional transactionData
     * @return HTTP 201 (Created) with the created transaction details
     */
    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(@RequestBody @Valid TransactionCreateRequest request) {
        Transaction transaction = transactionMapper.toEntity(request);
        TransactionResponse response = transactionService.createTransaction(transaction);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves a transaction by its internal ID.
     *
     * @param id the ID of the transaction to retrieve
     * @return HTTP 200 (OK) with the transaction details
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable Long id) {
        TransactionResponse response = transactionService.getTransaction(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Lists all transactions.
     *
     * @return HTTP 200 (OK) with a list of all transaction responses
     */
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> listTransactions() {
        List<TransactionResponse> transactions = transactionService.listTransactions();
        return ResponseEntity.ok(transactions);
    }

    /**
     * Updates an existing transaction by ID.
     *
     * @param id      the ID of the transaction to update
     * @param request the update request containing new values for type, actor, and/or transactionData
     * @return HTTP 200 (OK) with the updated transaction
     */
    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> updateTransaction(
            @PathVariable Long id,
            @RequestBody @Valid TransactionUpdateRequest request) {
        Transaction transaction = transactionMapper.toEntity(request);
        TransactionResponse response = transactionService.updateTransaction(id, transaction);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a transaction by ID.
     *
     * @param id the ID of the transaction to delete
     * @return HTTP 204 (No Content) if deletion was successful
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        log.info("Transaction deleted: {}", id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Searches transactions based on filter, pagination, and sorting criteria.
     * <p>
     * This endpoint supports flexible filtering by:
     * <ul>
     *     <li>externalId</li>
     *     <li>actor</li>
     *     <li>type</li>
     *     <li>createdAfter / createdBefore (range)</li>
     * </ul>
     * It also supports pagination (page, size) and sorting by any field (e.g., createdAt).
     *
     * @param request the search request containing filter and pagination parameters
     * @return paginated list of matching transaction responses
     */
    @PostMapping("/search")
    public ResponseEntity<Page<TransactionResponse>> searchTransactions(
            @RequestBody TransactionSearchRequest request) {
        Page<TransactionResponse> result = transactionService.searchTransactions(request);
        return ResponseEntity.ok(result);
    }
}

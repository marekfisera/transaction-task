package com.mfisera.transaction_task.controller;

import com.mfisera.transaction_task.dto.request.ExternalTransactionRequest;
import com.mfisera.transaction_task.dto.response.ExternalTransactionResponse;
import com.mfisera.transaction_task.service.TransactionIngestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller responsible for ingesting transactions from external systems.
 * <p>
 * This controller is versioned under <code>/api/v1/transactions/ingest</code> and
 * exposes a single endpoint to receive and process incoming transaction data.
 * </p>
 *
 * <p>
 * Only the external ID is returned in the response to avoid exposing internal IDs.
 * </p>
 */
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/v1/transactions/ingest")
@RestController
public class TransactionIngestController {

    private final TransactionIngestService transactionIngestService;

    /**
     * Accepts and processes a transaction received from an external system.
     * <p>
     * Validates the input request and delegates the ingestion logic to the service layer.
     * </p>
     *
     * @param request the transaction ingestion request containing externalId, timestamp,
     *                actor, type, and transactionData
     * @return HTTP 201 (Created) with the external transaction ID for traceability
     */
    @PostMapping
    public ResponseEntity<ExternalTransactionResponse> ingestTransaction(
            @Valid @RequestBody ExternalTransactionRequest request) {

        log.debug("Received transaction ingestion request: {}", request);
        ExternalTransactionResponse response = transactionIngestService.ingest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

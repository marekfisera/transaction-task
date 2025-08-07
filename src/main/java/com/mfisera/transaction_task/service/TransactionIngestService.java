package com.mfisera.transaction_task.service;

import com.mfisera.transaction_task.dto.request.ExternalTransactionRequest;
import com.mfisera.transaction_task.dto.response.ExternalTransactionResponse;

/**
 * Service interface for ingesting transactions from external systems.
 * <p>
 * This service is responsible for handling incoming transaction data from external sources,
 * validating and transforming it, and persisting it into the internal system.
 * It returns a response containing the external ID for tracing purposes.
 * </p>
 */
public interface TransactionIngestService {

    /**
     * Ingests a transaction received from an external system.
     *
     * <p>
     * Validates the payload and persists the transaction to the internal database.
     * Converts the incoming request into a {@link com.mfisera.transaction_task.model.Transaction} entity,
     * assigns the current timestamp, and saves it. The internal ID is not exposed in the response.
     * </p>
     *
     * @param request the validated external transaction payload
     * @return {@link ExternalTransactionResponse} containing the external ID and status
     */
    ExternalTransactionResponse ingest(ExternalTransactionRequest request);
}

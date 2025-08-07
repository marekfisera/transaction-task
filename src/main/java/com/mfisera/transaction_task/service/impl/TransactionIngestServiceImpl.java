package com.mfisera.transaction_task.service.impl;

import com.mfisera.transaction_task.dto.request.ExternalTransactionRequest;
import com.mfisera.transaction_task.dto.response.ExternalTransactionResponse;
import com.mfisera.transaction_task.mapper.ExternalTransactionMapper;
import com.mfisera.transaction_task.model.Transaction;
import com.mfisera.transaction_task.repository.TransactionRepository;
import com.mfisera.transaction_task.service.TransactionIngestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class TransactionIngestServiceImpl implements TransactionIngestService {

    private final TransactionRepository transactionRepository;
    private final ExternalTransactionMapper transactionMapper;

    @Override
    public ExternalTransactionResponse ingest(ExternalTransactionRequest request) {
        Transaction entity = transactionMapper.toEntity(request);
        Transaction saved = transactionRepository.save(entity);
        log.info("Ingested transaction from external ID={}, internal ID={}, {}", request.getExternalId(), saved.getId(), saved);
        return new ExternalTransactionResponse(request.getExternalId());
    }
}

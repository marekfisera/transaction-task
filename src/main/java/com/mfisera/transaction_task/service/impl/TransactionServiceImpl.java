package com.mfisera.transaction_task.service.impl;

import com.mfisera.transaction_task.dto.request.TransactionSearchRequest;
import com.mfisera.transaction_task.dto.response.TransactionResponse;
import com.mfisera.transaction_task.exception.TransactionNotFoundException;
import com.mfisera.transaction_task.mapper.TransactionMapper;
import com.mfisera.transaction_task.model.Transaction;
import com.mfisera.transaction_task.repository.TransactionRepository;
import com.mfisera.transaction_task.repository.specification.TransactionSpecification;
import com.mfisera.transaction_task.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    @Override
    public TransactionResponse createTransaction(Transaction transaction) {
        transaction.setCreatedAt(LocalDateTime.now());

        Transaction saved = transactionRepository.save(transaction);
        log.info("Created transaction: id={}, externalId={}, {}", saved.getId(), saved.getExternalId(), saved);

        return transactionMapper.toResponse(saved);
    }

    @Override
    public TransactionResponse getTransaction(Long id) {
        Transaction found = getTransactionOrThrow(id);
        return transactionMapper.toResponse(found);
    }

    @Override
    public List<TransactionResponse> listTransactions() {
        return transactionRepository.findAll().stream()
                .map(transactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionResponse updateTransaction(Long id, Transaction updated) {
        Transaction existing = getTransactionOrThrow(id);

        existing.setType(updated.getType());
        existing.setActor(updated.getActor());
        existing.setTransactionData(updated.getTransactionData());

        Transaction saved = transactionRepository.save(existing);
        log.info("Updated transaction: id={}, externalId={} to: {}", saved.getId(), saved.getExternalId(), saved);

        return transactionMapper.toResponse(saved);
    }

    @Override
    public void deleteTransaction(Long id) {
        Transaction existing = getTransactionOrThrow(id);
        transactionRepository.delete(existing);
        log.info("Deleted transaction: id={}, externalId={}", existing.getId(), existing.getExternalId());
    }

    @Override
    public Page<TransactionResponse> searchTransactions(TransactionSearchRequest request) {
        Specification<Transaction> spec = TransactionSpecification.fromRequest(request);

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt"); // default
        if (request.sortBy() != null && request.sortDirection() != null) {
            Sort.Direction direction = Sort.Direction.valueOf(request.sortDirection().name());
            sort = Sort.by(direction, request.sortBy());
        }

        Pageable pageable = PageRequest.of(
                request.page() != null ? request.page() : 0,
                request.size() != null ? request.size() : 10,
                sort
        );

        return transactionRepository.findAll(spec, pageable)
                .map(transactionMapper::toResponse);

    }

    private Transaction getTransactionOrThrow(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Transaction with ID {} not found", id);
                    return new TransactionNotFoundException(id);
                });
    }

}

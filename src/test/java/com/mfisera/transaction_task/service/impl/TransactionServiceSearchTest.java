package com.mfisera.transaction_task.service.impl;

import com.mfisera.transaction_task.dto.request.SortDirection;
import com.mfisera.transaction_task.dto.request.TransactionSearchRequest;
import com.mfisera.transaction_task.dto.response.TransactionResponse;
import com.mfisera.transaction_task.model.Transaction;
import com.mfisera.transaction_task.repository.TransactionRepository;
import com.mfisera.transaction_task.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class TransactionServiceSearchTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setupSearchTestData() {
        transactionRepository.deleteAll();

        transactionRepository.saveAll(List.of(
                new Transaction(null, 1L, "actor1", "type1", LocalDateTime.now().minusDays(2), "{\"amount\":100}"),
                new Transaction(null, 2L, "actor2", "type2", LocalDateTime.now().minusDays(1), "{\"amount\":50}"),
                new Transaction(null, 1L, "actor1", "type1", LocalDateTime.now(), "{\"amount\":200}")
        ));
    }

    @Test
    void searchByExternalId_shouldReturnMatchingTransactions() {
        TransactionSearchRequest request = new TransactionSearchRequest(1L, null, null, null, null, null, null, 0, 10);
        Page<TransactionResponse> result = transactionService.searchTransactions(request);

        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream().allMatch(r -> r.getExternalId().equals(1L)));
    }

    @Test
    void searchByActor_shouldReturnOnlyActor1Transactions() {
        TransactionSearchRequest request = new TransactionSearchRequest(null, "actor1", null, null, null, null, null, 0, 10);
        Page<TransactionResponse> result = transactionService.searchTransactions(request);

        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream().allMatch(r -> r.getActor().equals("actor1")));
    }

    @Test
    void searchByType_shouldReturnOnlyType2Transactions() {
        TransactionSearchRequest request = new TransactionSearchRequest(null, null, "type2", null, null, null, null, 0, 10);
        Page<TransactionResponse> result = transactionService.searchTransactions(request);

        assertEquals(1, result.getTotalElements());
        assertEquals("type2", result.getContent().getFirst().getType());
    }

    @Test
    void searchByCreatedAfter_shouldReturnOnlyRecentTransactions() {
        TransactionSearchRequest request = new TransactionSearchRequest(null, null, null,
                LocalDateTime.now().minusHours(12), null, null, null, 0, 10);
        Page<TransactionResponse> result = transactionService.searchTransactions(request);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void searchByCreatedBefore_shouldReturnOnlyOldTransactions() {
        TransactionSearchRequest request = new TransactionSearchRequest(null, null, null,
                null, LocalDateTime.now().minusHours(12), null, null, 0, 10);
        Page<TransactionResponse> result = transactionService.searchTransactions(request);

        assertEquals(2, result.getTotalElements());
    }

    @Test
    void searchWithSortingDescending_shouldReturnLatestFirst() {
        TransactionSearchRequest request = new TransactionSearchRequest(null, null, null,
                null, null, "createdAt", SortDirection.DESC, 0, 10);
        Page<TransactionResponse> result = transactionService.searchTransactions(request);

        assertTrue(result.getContent().getFirst().getCreatedAt().isAfter(result.getContent().get(1).getCreatedAt()));
    }

    @Test
    void searchWithPagination_shouldReturnPageOfSizeOne() {
        TransactionSearchRequest request = new TransactionSearchRequest(null, null, null,
                null, null, "createdAt", SortDirection.ASC, 0, 1);
        Page<TransactionResponse> result = transactionService.searchTransactions(request);

        assertEquals(1, result.getContent().size());
        assertEquals(3, result.getTotalElements());
    }

}

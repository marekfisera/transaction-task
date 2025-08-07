package com.mfisera.transaction_task.service.impl;

import com.mfisera.transaction_task.dto.request.ExternalTransactionRequest;
import com.mfisera.transaction_task.dto.response.ExternalTransactionResponse;
import com.mfisera.transaction_task.model.Transaction;
import com.mfisera.transaction_task.repository.TransactionRepository;
import com.mfisera.transaction_task.service.TransactionIngestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class TransactionIngestServiceImplTest {

    @Autowired
    private TransactionIngestService transactionIngestService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void ingest_shouldSaveTransactionToDatabaseAndReturnCorrectResponse() {
        // given
        ExternalTransactionRequest request = new ExternalTransactionRequest();
        request.setExternalId(123L);
        request.setType("type");
        request.setActor("actor");
        request.setTimestamp(Instant.now());
        request.setTransactionData(Map.of("key1", "value1", "key2", "value2"));

        // when
        ExternalTransactionResponse response = transactionIngestService.ingest(request);

        // then
        assertEquals(123L, response.getExternalId());

        List<Transaction> stored = transactionRepository.findAll();
        assertEquals(1, stored.size());

        Transaction tx = stored.getFirst();
        assertEquals("type", tx.getType());
        assertEquals("actor", tx.getActor());
        assertTrue(tx.getTransactionData().contains("\"key1\":\"value1\""));
        assertTrue(tx.getTransactionData().contains("\"key2\":\"value2\""));
    }
}

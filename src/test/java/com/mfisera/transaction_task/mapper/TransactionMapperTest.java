package com.mfisera.transaction_task.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mfisera.transaction_task.dto.request.TransactionCreateRequest;
import com.mfisera.transaction_task.dto.request.TransactionUpdateRequest;
import com.mfisera.transaction_task.dto.response.TransactionResponse;
import com.mfisera.transaction_task.exception.BadRequestException;
import com.mfisera.transaction_task.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionMapperTest {

    private TransactionMapper transactionMapper;

    @BeforeEach
    void setUp() {
        transactionMapper = new TransactionMapper(new ObjectMapper());
    }

    @Test
    void testToEntity_fromCreateRequest() {
        TransactionCreateRequest request = new TransactionCreateRequest();
        request.setType("typeA");
        request.setActor("actorX");
        request.setTransactionData(Map.of("key1", "value1",
                "key2", "value2"));

        Transaction entity = transactionMapper.toEntity(request);

        assertEquals("typeA", entity.getType());
        assertEquals("actorX", entity.getActor());
        assertNotNull(entity.getTransactionData());
        assertTrue(entity.getTransactionData().contains("\"key1\":\"value1\""));
        assertTrue(entity.getTransactionData().contains("\"key2\":\"value2\""));
    }

    @Test
    void testToEntity_fromUpdateRequest() {
        TransactionUpdateRequest request = new TransactionUpdateRequest();
        request.setType("typeB");
        request.setActor("actorY");
        request.setTransactionData(Map.of("key1", "value1",
                "key2", "value2"));

        Transaction entity = transactionMapper.toEntity(request);

        assertEquals("typeB", entity.getType());
        assertEquals("actorY", entity.getActor());
        assertNotNull(entity.getTransactionData());
        assertTrue(entity.getTransactionData().contains("\"key1\":\"value1\""));
        assertTrue(entity.getTransactionData().contains("\"key2\":\"value2\""));
    }

    @Test
    void testToResponse_validTransaction() {
        Transaction transaction = Transaction.builder()
                .id(42L)
                .externalId(1001L)
                .type("type")
                .actor("actor")
                .transactionData("{\"key1\":\"value1\",\"key2\":\"value2\"}")
                .createdAt(LocalDateTime.now())
                .build();

        TransactionResponse response = transactionMapper.toResponse(transaction);

        assertEquals(42L, response.getId());
        assertEquals(1001L, response.getExternalId());
        assertEquals("type", response.getType());
        assertEquals("actor", response.getActor());
        assertNotNull(response.getTransactionData());
        assertEquals("value1", response.getTransactionData().get("key1"));
        assertEquals("value2", response.getTransactionData().get("key2"));
    }

    @Test
    void testConvertJsonToMap_withInvalidJson_throwsException() {
        String invalidJson = "{invalidJson}"; // malformed

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                transactionMapper.toResponse(Transaction.builder()
                        .transactionData(invalidJson)
                        .build())
        );

        assertTrue(ex.getMessage().contains("Failed to parse transactionData JSON"));
    }

    @Test
    void testConvertMapToJson_producesValidJson() {
        TransactionCreateRequest request = new TransactionCreateRequest();
        request.setType("type");
        request.setActor("actor");
        request.setTransactionData(Map.of("key1", "value1",
                "key2", "value2"));

        Transaction entity = transactionMapper.toEntity(request);

        assertNotNull(entity.getTransactionData());
        assertTrue(entity.getTransactionData().contains("\"key1\":\"value1\""));
        assertTrue(entity.getTransactionData().contains("\"key2\":\"value2\""));
    }
}
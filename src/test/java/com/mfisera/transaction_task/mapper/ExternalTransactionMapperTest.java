package com.mfisera.transaction_task.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mfisera.transaction_task.dto.request.ExternalTransactionRequest;
import com.mfisera.transaction_task.exception.BadRequestException;
import com.mfisera.transaction_task.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ExternalTransactionMapperTest {

    private ExternalTransactionMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ExternalTransactionMapper(new ObjectMapper());
    }

    @Test
    void testToEntity_validRequest_mapsCorrectly() {
        ExternalTransactionRequest request = new ExternalTransactionRequest();
        request.setExternalId(123L);
        request.setType("type");
        request.setActor("actor");
        request.setTimestamp(Instant.now());
        request.setTransactionData(Map.of("key1", "value1", "key2", "value2"));

        Transaction result = mapper.toEntity(request);

        assertEquals(123L, result.getExternalId());
        assertEquals("type", result.getType());
        assertEquals("actor", result.getActor());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getTransactionData());
        assertTrue(result.getTransactionData().contains("\"key1\":\"value1\""));
        assertTrue(result.getTransactionData().contains("\"key2\":\"value2\""));
    }

    @Test
    void testToEntity_invalidJson_throwsException() {
        ExternalTransactionRequest request = new ExternalTransactionRequest();
        request.setExternalId(123L);
        request.setType("BROKEN");
        request.setActor("user42");
        request.setTimestamp(Instant.now());

        // Cast away generics to insert a non-serializable object
        Map rawMap = new HashMap<>();
        rawMap.put("key", new Object());  // Object has no serializer
        request.setTransactionData((Map<String, String>) rawMap);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> mapper.toEntity(request));
        assertTrue(ex.getMessage().contains("Failed to convert transactionData to JSON"));
    }
}

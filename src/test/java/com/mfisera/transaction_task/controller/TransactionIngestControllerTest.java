package com.mfisera.transaction_task.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mfisera.transaction_task.dto.request.ExternalTransactionRequest;
import com.mfisera.transaction_task.model.Transaction;
import com.mfisera.transaction_task.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class TransactionIngestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void ingestTransaction_shouldReturn201AndSaveTransaction() throws Exception {
        // given
        ExternalTransactionRequest request = new ExternalTransactionRequest();
        request.setExternalId(123L);
        request.setType("type");
        request.setActor("external-system");
        request.setTimestamp(Instant.now());
        request.setTransactionData(Map.of("key1", "value1", "key2", "value2"));

        String body = objectMapper.writeValueAsString(request);

        // when + then
        mockMvc.perform(post("/api/v1/transactions/ingest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.externalId").value(123L));

        // verify DB
        var stored = transactionRepository.findAll();
        assertEquals(1, stored.size());

        Transaction tx = stored.getFirst();
        assertEquals("type", tx.getType());
        assertEquals("external-system", tx.getActor());
        assertNotNull(tx.getCreatedAt());
        assertTrue(tx.getTransactionData().contains("\"key1\":\"value1\""));
        assertTrue(tx.getTransactionData().contains("\"key2\":\"value2\""));
    }

    @Test
    void shouldReturn400_whenRequestIsInvalid() throws Exception {
        ExternalTransactionRequest invalidRequest = new ExternalTransactionRequest();
        // all fields are null or blank by default

        mockMvc.perform(post("/api/v1/transactions/ingest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.externalId").value("must not be null"))
                .andExpect(jsonPath("$.timestamp").value("must not be null"))
                .andExpect(jsonPath("$.type").value("must not be blank"))
                .andExpect(jsonPath("$.actor").value("must not be blank"));
    }
}

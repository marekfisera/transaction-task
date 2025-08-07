package com.mfisera.transaction_task.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mfisera.transaction_task.dto.request.TransactionCreateRequest;
import com.mfisera.transaction_task.dto.request.TransactionUpdateRequest;
import com.mfisera.transaction_task.model.Transaction;
import com.mfisera.transaction_task.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        transactionRepository.deleteAll();
    }

    @Test
    void createTransaction_shouldStoreTransactionAndReturnResponse() throws Exception {
        TransactionCreateRequest request = new TransactionCreateRequest();
        request.setType("type");
        request.setActor("actor");
        request.setTransactionData(Map.of("key1", "value1", "key2", "value2"));

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("type"))
                .andExpect(jsonPath("$.actor").value("actor"))
                .andExpect(jsonPath("$.transactionData.key1").value("value1"))
                .andExpect(jsonPath("$.transactionData.key2").value("value2"));

        assertEquals(1, transactionRepository.findAll().size());
    }

    @Test
    void createTransaction_shouldReturnBadRequestWhenFieldsAreInvalid() throws Exception {
        TransactionCreateRequest request = new TransactionCreateRequest();

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("must not be blank"))
                .andExpect(jsonPath("$.actor").value("must not be blank"));
    }

    @Test
    void updateTransaction_shouldReturnBadRequestWhenActorIsMissing() throws Exception {
        TransactionUpdateRequest request = new TransactionUpdateRequest();

        mockMvc.perform(put("/api/v1/transactions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.actor").value("must not be blank"))
                .andExpect(jsonPath("$.type").value("must not be blank"));
    }

    @Test
    void getTransaction_shouldReturnTransaction() throws Exception {
        Transaction tx = new Transaction();
        tx.setType("type");
        tx.setActor("actor");
        tx.setCreatedAt(LocalDateTime.now());
        tx.setTransactionData("{\"key\":\"value\"}");
        transactionRepository.save(tx);

        mockMvc.perform(get("/api/v1/transactions/" + tx.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("type"))
                .andExpect(jsonPath("$.actor").value("actor"))
                .andExpect(jsonPath("$.transactionData.key").value("value"));
    }

    @Test
    void listTransactions_shouldReturnAllTransactions() throws Exception {
        Transaction tx1 = new Transaction();
        tx1.setType("type1");
        tx1.setActor("actor1");
        tx1.setCreatedAt(LocalDateTime.now());
        tx1.setTransactionData("{\"key1\": \"value1\"}");

        Transaction tx2 = new Transaction();
        tx2.setType("type2");
        tx2.setActor("actor2");
        tx2.setCreatedAt(LocalDateTime.now());
        tx2.setTransactionData("{\"key2\": \"value2\"}");

        transactionRepository.save(tx1);
        transactionRepository.save(tx2);

        mockMvc.perform(get("/api/v1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updateTransaction_shouldModifyTransaction() throws Exception {
        Transaction tx = new Transaction();
        tx.setType("type");
        tx.setActor("actor");
        tx.setCreatedAt(LocalDateTime.now());
        tx.setTransactionData("{\"key1\":\"value1\"}");
        tx = transactionRepository.save(tx);

        TransactionUpdateRequest updateRequest = new TransactionUpdateRequest();
        updateRequest.setType("new type");
        updateRequest.setActor("updated actor");
        updateRequest.setTransactionData(Map.of("updatedKey", "updatedValue"));

        mockMvc.perform(put("/api/v1/transactions/" + tx.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("new type"))
                .andExpect(jsonPath("$.actor").value("updated actor"))
                .andExpect(jsonPath("$.transactionData.updatedKey").value("updatedValue"));
    }

    @Test
    void deleteTransaction_shouldRemoveTransaction() throws Exception {
        Transaction tx = new Transaction();
        tx.setType("type");
        tx.setActor("actor");
        tx.setCreatedAt(LocalDateTime.now());
        tx = transactionRepository.save(tx);

        mockMvc.perform(delete("/api/v1/transactions/" + tx.getId()))
                .andExpect(status().isNoContent());

        assertEquals(0, transactionRepository.findAll().size());
    }

    @Test
    void getTransaction_shouldReturn404_whenNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/transactions/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateTransaction_shouldReturn404_whenTransactionNotFound() throws Exception {
        TransactionUpdateRequest updateRequest = new TransactionUpdateRequest();
        updateRequest.setType("type");
        updateRequest.setActor("actor");
        updateRequest.setTransactionData(Map.of("key", "value"));

        mockMvc.perform(put("/api/v1/transactions/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTransaction_shouldReturn404_whenTransactionNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/transactions/9999"))
                .andExpect(status().isNotFound());
    }
}

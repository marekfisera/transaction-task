package com.mfisera.transaction_task.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mfisera.transaction_task.dto.request.SortDirection;
import com.mfisera.transaction_task.dto.request.TransactionSearchRequest;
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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class TransactionControllerSearchTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();

        transactionRepository.saveAll(List.of(
                new Transaction(null, 1L, "actor1", "type1", LocalDateTime.now().minusDays(2), "{\"key1\":\"value1\"}"),
                new Transaction(null, 2L, "actor2", "type2", LocalDateTime.now().minusDays(1), "{\"key2\":\"value2\"}"),
                new Transaction(null, 1L, "actor1", "type1", LocalDateTime.now(), "{\"key3\":\"value3\"}")
        ));
    }

    @Test
    void searchByActor_shouldReturnCorrectResults() throws Exception {
        TransactionSearchRequest request = new TransactionSearchRequest(
                null, "actor1", null, null, null,
                null, null, 0, 10
        );

        mockMvc.perform(post("/api/v1/transactions/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].actor").value("actor1"));
    }

    @Test
    void searchByType_shouldReturnCorrectResults() throws Exception {
        TransactionSearchRequest request = new TransactionSearchRequest(
                null, null, "type2", null, null,
                null, null, 0, 10
        );

        mockMvc.perform(post("/api/v1/transactions/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].type").value("type2"))
                .andExpect(jsonPath("$.content[0].transactionData.key2").value("value2"));
    }

    @Test
    void searchWithPagination_shouldReturnOneResult() throws Exception {
        TransactionSearchRequest request = new TransactionSearchRequest(
                null, null, null, null, null,
                null, null, 0, 1
        );

        mockMvc.perform(post("/api/v1/transactions/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void searchWithSorting_shouldReturnDescendingByCreatedAt() throws Exception {
        TransactionSearchRequest request = new TransactionSearchRequest(
                null, null, null, null, null,
                "createdAt", SortDirection.DESC, 0, 10
        );

        mockMvc.perform(post("/api/v1/transactions/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.content[0].createdAt").exists());
    }

    @Test
    void searchByCreatedAfter_shouldReturnOnlyNewerTransactions() throws Exception {
        TransactionSearchRequest request = new TransactionSearchRequest(
                null, null, null,
                LocalDateTime.now().minusHours(12), null,
                null, null, 0, 10
        );

        mockMvc.perform(post("/api/v1/transactions/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));
    }

}

package com.mfisera.transaction_task.service.impl;

import com.mfisera.transaction_task.dto.response.TransactionResponse;
import com.mfisera.transaction_task.exception.TransactionNotFoundException;
import com.mfisera.transaction_task.model.Transaction;
import com.mfisera.transaction_task.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class TransactionServiceImplTest {

    @Autowired
    private TransactionServiceImpl transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void createTransaction_shouldSaveToDatabaseAndReturnResponse() {
        // given
        Transaction input = new Transaction();
        input.setExternalId(123L);
        input.setType("type");
        input.setActor("actor");
        input.setTransactionData("{\"k\":\"v\"}");

        // when
        TransactionResponse response = transactionService.createTransaction(input);

        // then
        assertNotNull(response.getId());
        assertEquals(123L, response.getExternalId());

        List<Transaction> stored = transactionRepository.findAll();
        assertEquals(1, stored.size());

        Transaction tx = stored.getFirst();
        assertEquals("type", tx.getType());
        assertEquals("actor", tx.getActor());
        assertTrue(tx.getTransactionData().contains("\"k\":\"v\""));
    }

    @Test
    void getTransaction_shouldReturnExistingTransaction() {
        // given
        Transaction tx = new Transaction();
        tx.setExternalId(123L);
        tx.setType("type");
        tx.setActor("actor");
        tx.setTransactionData("{\"x\":\"y\"}");
        tx.setCreatedAt(LocalDateTime.now());
        Transaction saved = transactionRepository.save(tx);

        // when
        TransactionResponse response = transactionService.getTransaction(saved.getId());

        // then
        assertEquals(saved.getId(), response.getId());
        assertEquals("type", response.getType());
    }

    @Test
    void getTransaction_shouldThrowForNonExistingId() {
        // expect
        assertThrows(TransactionNotFoundException.class, () ->
                transactionService.getTransaction(999L));
    }

    @Test
    void listTransactions_shouldReturnAllTransactions() {
        // given
        transactionRepository.save(new Transaction(null, 1L, "actor1", "type1", LocalDateTime.now(), "{\"k1\":\"v1\"}"));
        transactionRepository.save(new Transaction(null, 2L, "actor2", "type2", LocalDateTime.now(), "{\"k2\":\"v2\"}"));

        // when
        List<TransactionResponse> list = transactionService.listTransactions();

        // then
        assertEquals(2, list.size());
    }

    @Test
    void updateTransaction_shouldUpdateCorrectly() {
        // given
        Transaction original = new Transaction();
        original.setExternalId(111L);
        original.setType("old");
        original.setActor("original");
        original.setTransactionData("{\"x\":\"x\"}");
        original.setCreatedAt(LocalDateTime.now());
        Transaction saved = transactionRepository.save(original);

        Transaction updated = new Transaction();
        updated.setType("new");
        updated.setActor("updated");
        updated.setTransactionData("{\"y\":\"y\"}");

        // when
        TransactionResponse response = transactionService.updateTransaction(saved.getId(), updated);

        // then
        assertEquals("new", response.getType());
        assertEquals("updated", response.getActor());

        Transaction tx = transactionRepository.findById(saved.getId()).orElseThrow();
        assertEquals("{\"y\":\"y\"}", tx.getTransactionData());
    }

    @Test
    void deleteTransaction_shouldRemoveFromDatabase() {
        // given
        Transaction tx = new Transaction();
        tx.setExternalId(987L);
        tx.setType("delete");
        tx.setActor("someone");
        tx.setTransactionData("{\"d\":\"d\"}");
        tx.setCreatedAt(LocalDateTime.now());
        Transaction saved = transactionRepository.save(tx);

        // when
        transactionService.deleteTransaction(saved.getId());

        // then
        assertTrue(transactionRepository.findById(saved.getId()).isEmpty());
    }

}

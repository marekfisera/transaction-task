package com.mfisera.transaction_task.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mfisera.transaction_task.dto.request.TransactionCreateRequest;
import com.mfisera.transaction_task.dto.request.TransactionUpdateRequest;
import com.mfisera.transaction_task.dto.response.TransactionResponse;
import com.mfisera.transaction_task.exception.BadRequestException;
import com.mfisera.transaction_task.model.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class TransactionMapper {

    private final ObjectMapper objectMapper;

    public Transaction toEntity(TransactionCreateRequest request) {
        return Transaction.builder()
                .type(request.getType())
                .actor(request.getActor())
                .transactionData(convertMapToJson(request.getTransactionData()))
                .build();
    }

    public Transaction toEntity(TransactionUpdateRequest request) {
        return Transaction.builder()
                .type(request.getType())
                .actor(request.getActor())
                .transactionData(convertMapToJson(request.getTransactionData()))
                .build();
    }

    public TransactionResponse toResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .externalId(transaction.getExternalId())
                .type(transaction.getType())
                .actor(transaction.getActor())
                .transactionData(convertJsonToMap(transaction.getTransactionData()))
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    private String convertMapToJson(Map<String, String> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Failed to convert transactionData to JSON", e);
        }
    }

    private Map<String, String> convertJsonToMap(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Failed to parse transactionData JSON", e);
        }
    }
}

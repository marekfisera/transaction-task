package com.mfisera.transaction_task.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mfisera.transaction_task.dto.request.ExternalTransactionRequest;
import com.mfisera.transaction_task.exception.BadRequestException;
import com.mfisera.transaction_task.model.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ExternalTransactionMapper {

    private final ObjectMapper objectMapper;

    public Transaction toEntity(ExternalTransactionRequest request) {
            return Transaction.builder()
                    .externalId(request.getExternalId())
                    .createdAt(LocalDateTime.ofInstant(request.getTimestamp(), ZoneId.systemDefault()))
                    .type(request.getType())
                    .actor(request.getActor())
                    .transactionData(convertMapToJson(request.getTransactionData()))
                    .build();
    }

    private String convertMapToJson(Map<String, String> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Failed to convert transactionData to JSON", e);
        }
    }
}

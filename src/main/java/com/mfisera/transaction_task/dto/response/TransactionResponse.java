package com.mfisera.transaction_task.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class TransactionResponse {
    private Long id;
    private Long externalId;
    private String type;
    private String actor;
    private Map<String, String> transactionData;
    private LocalDateTime createdAt;
}

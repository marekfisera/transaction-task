package com.mfisera.transaction_task.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class TransactionBaseRequest {
    @NotBlank
    protected String type;
    @NotBlank
    protected String actor;
    protected Map<String, String> transactionData;
}

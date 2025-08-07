package com.mfisera.transaction_task.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
public class ExternalTransactionRequest {

    @NotNull
    private Long externalId;

    @NotNull
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd.MM.yyyy HH:mm:ss", timezone = "Europe/Prague")
    private Instant timestamp;

    @NotBlank
    private String type;

    @NotBlank
    private String actor;

    private Map<String, String> transactionData;
}

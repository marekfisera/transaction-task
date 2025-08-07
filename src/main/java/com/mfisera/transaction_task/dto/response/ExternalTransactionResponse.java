package com.mfisera.transaction_task.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ExternalTransactionResponse {
    // response can be adjusted to return additional info if needed
    // don't want to expose more info than requested
    private Long externalId;
}

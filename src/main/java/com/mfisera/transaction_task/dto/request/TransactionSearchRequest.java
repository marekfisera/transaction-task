package com.mfisera.transaction_task.dto.request;

import java.time.LocalDateTime;

public record TransactionSearchRequest(
        Long externalId,
        String actor,
        String type,
        LocalDateTime createdAfter,
        LocalDateTime createdBefore,
        String sortBy,             // e.g., "createdAt"
        SortDirection sortDirection,      // "asc" or "desc"
        Integer page,              // 0-based
        Integer size               // size per page
) {}
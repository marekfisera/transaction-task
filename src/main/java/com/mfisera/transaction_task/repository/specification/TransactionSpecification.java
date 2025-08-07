package com.mfisera.transaction_task.repository.specification;

import com.mfisera.transaction_task.dto.request.TransactionSearchRequest;
import com.mfisera.transaction_task.model.Transaction;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class TransactionSpecification {
    public static Specification<Transaction> fromRequest(TransactionSearchRequest request) {
        Specification<Transaction> spec = Specification.not((root, query, cb) -> cb.isNull(root.get("id")));

        if (request.externalId() != null) {
            spec = spec.and(externalIdEquals(request.externalId()));
        }
        if (request.actor() != null) {
            spec = spec.and(actorLike(request.actor()));
        }
        if (request.type() != null) {
            spec = spec.and(typeEquals(request.type()));
        }
        if (request.createdAfter() != null) {
            spec = spec.and(createdAfter(request.createdAfter()));
        }
        if (request.createdBefore() != null) {
            spec = spec.and(createdBefore(request.createdBefore()));
        }

        return spec;
    }

    private static Specification<Transaction> externalIdEquals(Long externalId) {
        return (root, query, cb) -> externalId == null ? null : cb.equal(root.get("externalId"), externalId);
    }

    // could be also equals for exact actor match
    private static Specification<Transaction> actorLike(String actor) {
        return (root, query, cb) -> actor == null ? null : cb.like(cb.lower(root.get("actor")), "%" + actor.toLowerCase() + "%");
    }

    private static Specification<Transaction> typeEquals(String type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
    }

    private static Specification<Transaction> createdAfter(LocalDateTime from) {
        return (root, query, cb) -> from == null ? null : cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    private static Specification<Transaction> createdBefore(LocalDateTime to) {
        return (root, query, cb) -> to == null ? null : cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }
}

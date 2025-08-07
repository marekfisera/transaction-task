package com.mfisera.transaction_task.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Transaction {

    // internal id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    // ID provided by external authentication service, can be unique if specified
    @Column(name = "external_id")
    private Long externalId;

    // Flexible string field, can represent user, system, etc.
    @Column(nullable = false)
    private String actor;

    // for now flexible, can represent financial transaction, user actions, or any categorized activity
    // change to ENUM when exact type is known
    @Column(name = "transaction_type", nullable = false)
    private String type;

    // timestamp as name could lead to errors in some DB's as it can be reserved word
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Store raw transaction data as JSON in DB (TEXT), could be stored in separate table (key + Transaction_id PK)
    @Lob
    @Column(name = "transaction_data", columnDefinition = "TEXT")
    private String transactionData;
}

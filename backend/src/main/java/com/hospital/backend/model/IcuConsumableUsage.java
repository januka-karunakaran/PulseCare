package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "icu_consumable_usages")
public class IcuConsumableUsage {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String itemCode;
    private String batchLot;
    private int quantity;
    @Indexed(unique = true)
    private String idempotencyKey;
    private LocalDate expiryDate;
    private boolean recalled;
    private String recordedBy;
    private Instant recordedAt;
}

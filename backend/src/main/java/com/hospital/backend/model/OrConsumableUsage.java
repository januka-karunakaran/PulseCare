package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "or_consumable_usages")
public class OrConsumableUsage {
    @Id
    private String id;
    @Indexed
    private String caseId;
    private String itemCode;
    private String batchLotNumber;
    private int quantity;
    private String unit;
    @Indexed(unique = true)
    private String idempotencyKey;
    private BigDecimal unitCostSnapshot;
    private LocalDate expiryDate;
    private boolean quarantinedOrRecalled;
    private String recordedBy;
    private Instant recordedAt;
}

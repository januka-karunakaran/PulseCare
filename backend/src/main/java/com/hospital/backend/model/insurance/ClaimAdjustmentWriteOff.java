package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "insurance_adjustments_writeoffs")
public class ClaimAdjustmentWriteOff {
    @Id
    private String id;
    private String claimNumber;
    private String type;
    private BigDecimal amount;
    private String reasonCode;
    private String requestedBy;
    private String approvedBy;

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
}

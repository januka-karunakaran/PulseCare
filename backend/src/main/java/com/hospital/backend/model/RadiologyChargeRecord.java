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

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "radiology_charge_records")
public class RadiologyChargeRecord {
    @Id
    private String id;
    @Indexed
    private String orderId;
    private String patientId;
    @Indexed(unique = true)
    private String sourceEventKey;
    private String billingCode;
    private BigDecimal amount;
    private String currency;
    private String status; // PENDING, POSTED
    private String createdBy;
    private Instant createdAt;
}

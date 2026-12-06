package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ed_diagnostic_orders")
public class EdDiagnosticOrder {
    @Id
    private String id;
    @Indexed
    private String visitId;
    private String patientId;
    private String orderType; // LAB, IMAGING
    private String testCode;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private String status; // ORDERED, CANCELLED, COMPLETED
    private String orderedBy;
    private Instant orderedAt;
}

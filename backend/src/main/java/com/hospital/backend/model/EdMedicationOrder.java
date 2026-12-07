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
@Document(collection = "ed_medication_orders")
public class EdMedicationOrder {
    @Id
    private String id;
    @Indexed
    private String visitId;
    private String patientId;
    private String medicationCode;
    private String doseInstruction;
    private boolean allergyReviewed;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private String status; // ORDERED, VERIFIED_PHARMACY, CANCELLED
    private String orderedBy;
    private Instant orderedAt;
}

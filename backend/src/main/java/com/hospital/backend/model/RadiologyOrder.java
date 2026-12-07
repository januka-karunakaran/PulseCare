package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "radiology_orders")
public class RadiologyOrder {
    @Id
    private String id;
    @Indexed(unique = true)
    private String orderNumber;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    @Indexed
    private String patientId;
    private String encounterId;
    private String siteId;
    private String examCode;
    private String modalityType;
    private String clinicalIndication;
    private String requestingClinicianId;
    private String status; // ORDERED, SCHEDULED, IN_PROGRESS, PERFORMED, REPORTED, CANCELLED
    @Version
    private Long version;
    @CreatedDate
    private Instant createdAt;
}

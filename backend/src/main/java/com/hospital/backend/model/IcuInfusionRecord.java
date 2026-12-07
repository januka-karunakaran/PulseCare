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
@Document(collection = "icu_infusion_records")
public class IcuInfusionRecord {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String orderId;
    private String status; // STARTED, STOPPED, HELD
    @Indexed(unique = true)
    private String idempotencyKey;
    private String documentedBy;
    private Instant occurredAt;
}

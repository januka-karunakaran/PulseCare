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
@Document(collection = "surgical_exception_events")
public class SurgicalExceptionEvent {
    @Id
    private String id;
    @Indexed
    private String caseId;
    private String exceptionType; // EMERGENCY_OVERRIDE, COMPLICATION_REPORTED, CASE_POSTPONED
    private String policyReference;
    private String reason;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private String authorizedBy;
    private Instant occurredAt;
}

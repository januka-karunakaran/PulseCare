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
@Document(collection = "ed_safety_flags")
public class EdSafetyFlag {
    @Id
    private String id;
    @Indexed
    private String visitId;
    private String flagType; // ISOLATION, DETERIORATION_REVIEW, HIGH_RISK
    private String policyTemplateVersion;
    private boolean closed;
    private String initiatedBy;
    private Instant initiatedAt;
    private String closedBy;
    private Instant closedAt;
}

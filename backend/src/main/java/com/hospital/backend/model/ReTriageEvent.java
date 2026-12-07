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
@Document(collection = "ed_retriage_events")
public class ReTriageEvent {
    @Id
    private String id;
    @Indexed
    private String visitId;
    private String previousCategory;
    private String newCategory;
    private String reasonForChange;
    private String policyVersion;
    private String clinicianId;
    private Instant occurredAt;
}

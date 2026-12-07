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
@Document(collection = "radiology_critical_findings")
public class RadiologyCriticalFinding {
    @Id
    private String id;
    @Indexed(unique = true)
    private String reportId;
    private String flaggedBy;
    private Instant flaggedAt;
    private boolean acknowledged;
    private String acknowledgedBy;
    private Instant acknowledgedAt;
}

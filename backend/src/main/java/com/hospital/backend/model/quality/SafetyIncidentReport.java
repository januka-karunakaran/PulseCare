package com.hospital.backend.model.quality;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "safety_incident_reports")
public class SafetyIncidentReport {
    @Id
    private String id;
    private String facilityId;
    private String department;
    private String category;
    private String description;
    private String reporterStaffId;
    @Builder.Default
    private String status = "SUBMITTED";
    private Instant reportedAtUtc;
}

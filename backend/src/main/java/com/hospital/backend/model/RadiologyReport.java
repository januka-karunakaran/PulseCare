package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "radiology_reports")
public class RadiologyReport {
    @Id
    private String id;
    @Indexed
    private String orderId;
    private String studyInstanceUid;
    private String patientId;
    private String findings;
    private String impression;
    private String status; // DRAFT, FINAL_SIGNED, AMENDED
    private String signedBy;
    private Instant signedAt;
    private String amendmentOfReportId;
    @Version
    private Long version;
}

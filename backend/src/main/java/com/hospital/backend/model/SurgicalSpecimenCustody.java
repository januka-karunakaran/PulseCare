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
@Document(collection = "surgical_specimen_custody")
public class SurgicalSpecimenCustody {
    @Id
    private String id;
    @Indexed
    private String caseId;
    private String patientId;
    @Indexed(unique = true)
    private String containerLabelId;
    private String specimenType;
    private String collectedBy;
    private Instant collectedAt;
    private String receivedByLabStaffId;
    private Instant receivedAt;
    private String status; // COLLECTED, IN_TRANSIT, RECEIVED_BY_LAB
}

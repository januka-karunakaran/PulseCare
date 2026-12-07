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
@Document(collection = "ed_triage_assessments")
public class TriageAssessment {
    @Id
    private String id;
    @Indexed(unique = true)
    private String visitId;
    private String policyVersion;
    private String assignedCategory;
    private String chiefComplaint;
    private String notes;
    private String signedByClinicianId;
    private Instant signedAt;
}

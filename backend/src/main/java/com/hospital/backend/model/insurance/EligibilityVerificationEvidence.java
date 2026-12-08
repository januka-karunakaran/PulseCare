package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "insurance_eligibility_evidence")
public class EligibilityVerificationEvidence {
    @Id
    private String id;
    private String policyRef;
    private String status = "UNKNOWN";
    private String evidenceSource;
    private String verifiedBy;
    private Instant verifiedAtUtc;
}

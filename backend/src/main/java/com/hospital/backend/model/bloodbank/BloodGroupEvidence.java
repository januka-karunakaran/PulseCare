package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_group_evidence")
public class BloodGroupEvidence {
    @Id
    private String id;

    @Indexed(unique = true)
    private String unitBarcode;

    private String aboGroup;
    private String rhFactor;
    private String sourceAccession;
    private String evidenceStatus = "UNVERIFIED";
    private String signedBy;
    private Instant signedAtUtc;
}

package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_crossmatch_attestations")
public class CrossmatchAttestation {
    @Id
    private String id;
    private String specimenId;
    private String patientId;
    private String unitBarcode;
    private String method;
    private String attestationStatus = "VERIFIED_HUMAN_ATTESTATION";
    private String attestedBy;
    private Instant attestedAtUtc = Instant.now();
    private Instant validUntilUtc;
}

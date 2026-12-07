package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_specimen_custody")
public class TransfusionSpecimenCustody {
    @Id
    private String id;

    @Indexed(unique = true)
    private String specimenId;

    @Indexed
    private String patientId;

    private String collectedBy;
    private boolean bedsideIdentityVerified = false;
    private String status = "COLLECTED";
    private Instant collectedAtUtc = Instant.now();
}

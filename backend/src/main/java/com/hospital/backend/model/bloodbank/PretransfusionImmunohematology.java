package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_immunohematology_tests")
public class PretransfusionImmunohematology {
    @Id
    private String id;

    @Indexed(unique = true)
    private String specimenId;

    private String patientId;
    private String aboRhResult;
    private String antibodyScreenResult;
    private String specialistSignedBy;
    private String status = "UNVERIFIED";
    private Instant signedAtUtc;
}

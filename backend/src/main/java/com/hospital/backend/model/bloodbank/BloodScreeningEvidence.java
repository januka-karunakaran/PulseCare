package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_screening_evidence")
public class BloodScreeningEvidence {
    @Id
    private String id;

    @Indexed(unique = true)
    private String unitBarcode;

    private String assayRef;
    private String screeningStatus = "NOT_TESTED";
    private String verifiedBy;
    private Instant verifiedAtUtc;
}

package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "blood_donor_references")
public class RestrictedDonorReference {
    @Id
    private String id;

    @Indexed(unique = true)
    private String donorToken;

    private String sourceType = "EXTERNAL_SUPPLIED_ONLY";
    private boolean consentVerified = false;
    private String eligibilityStatus = "UNVERIFIED";
}

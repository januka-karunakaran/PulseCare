package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_units")
public class BloodUnit {
    @Id
    private String id;

    @Indexed(unique = true)
    private String unitBarcode;

    private String parentCollectionId;
    private String componentCode;
    private String siteCode;
    private String storageLocation;
    private String status = "QUARANTINED";
    private String attachedPatientId;
    private Instant expiryUtc;

    @Version
    private Long version;
}

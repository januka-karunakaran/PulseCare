package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_collection_events")
public class BloodCollectionEvent {
    @Id
    private String id;

    @Indexed(unique = true)
    private String collectionId;

    private String donorToken;
    private String siteCode;
    private String consentRef;
    private String signedBy;
    private Instant collectedAtUtc = Instant.now();
    private boolean immutable = true;
    private String status = "PENDING_SCREENING";
}

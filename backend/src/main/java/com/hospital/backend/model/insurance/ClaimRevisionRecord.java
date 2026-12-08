package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "insurance_claim_revisions")
public class ClaimRevisionRecord {
    @Id
    private String id;
    private String originalClaimNumber;
    private String replacementClaimNumber;
    private String justification;
    private String createdBy;
    private Instant createdAtUtc = Instant.now();
}

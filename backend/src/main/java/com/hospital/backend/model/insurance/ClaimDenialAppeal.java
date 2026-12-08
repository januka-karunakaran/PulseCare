package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "insurance_denial_appeals")
public class ClaimDenialAppeal {
    @Id
    private String id;

    @Indexed(unique = true)
    private String appealNumber;

    @Indexed(unique = true)
    private String claimNumber;

    private String denialReasonCode;
    private String status = "OPEN";
}

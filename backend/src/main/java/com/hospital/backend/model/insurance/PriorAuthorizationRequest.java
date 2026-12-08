package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "insurance_prior_authorizations")
public class PriorAuthorizationRequest {
    @Id
    private String id;

    @Indexed(unique = true)
    private String preauthNumber;

    private String patientId;
    private String encounterId;
    private String payerCode;
    private String requestedBy;
    private String status = "PENDING";

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
}

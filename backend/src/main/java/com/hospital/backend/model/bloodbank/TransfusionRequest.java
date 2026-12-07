package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "blood_transfusion_requests")
public class TransfusionRequest {
    @Id
    private String id;

    @Indexed(unique = true)
    private String requestNumber;

    @Indexed
    private String patientId;

    private String encounterId;
    private String componentCode;
    private int unitsRequested = 1;
    private String priority = "ROUTINE";
    private String clinicalIndication;
    private String consentRef;
    private String requestedBy;
    private String status = "PENDING";

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
}

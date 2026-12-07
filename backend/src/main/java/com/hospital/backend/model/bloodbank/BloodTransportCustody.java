package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_transport_custody")
public class BloodTransportCustody {
    @Id
    private String id;
    private String unitBarcode;
    private String fromSite;
    private String toWard;
    private String dispatchedBy;
    private String receivedBy;
    private String transportConditionProvenance = "MANUAL_NOT_LIVE";
    private String status = "IN_TRANSIT";
    private Instant dispatchedAtUtc = Instant.now();
}

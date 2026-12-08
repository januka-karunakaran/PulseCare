package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transport_prehospital_observations")
public class PrehospitalObservation {
    @Id
    private String id;
    private String dispatchNumber;
    private String patientId;
    private String vitalSignsSummary;
    private String provenance = "MANUAL_NOT_LIVE";
    private String recordedBy;
    private Instant observedAtUtc;
    private Instant recordedAtUtc = Instant.now();
}

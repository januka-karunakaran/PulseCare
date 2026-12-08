package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transport_transit_medications")
public class TransitMedicationRecord {
    @Id
    private String id;
    private String dispatchNumber;
    private String patientId;
    private String orderRef;
    private String medicationName;
    private String administeredBy;
    private Instant administeredAtUtc = Instant.now();
}

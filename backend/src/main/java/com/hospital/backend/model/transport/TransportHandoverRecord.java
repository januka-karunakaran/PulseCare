package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transport_handovers")
public class TransportHandoverRecord {
    @Id
    private String id;
    private String dispatchNumber;
    private String patientId;
    private boolean patientIdentityVerified;
    private String crewSignedBy;
    private String receivingClinicianSignedBy;
    private Instant handedOverAtUtc = Instant.now();
    private boolean immutable = true;
}

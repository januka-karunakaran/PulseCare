package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_reaction_incidents")
public class TransfusionReactionIncident {
    @Id
    private String id;
    private String unitBarcode;
    private String patientId;
    private String severity;
    private String symptoms;
    private String reportedBy;
    private String status = "OPEN_ESCALATED";
    private Instant reportedAtUtc = Instant.now();
}

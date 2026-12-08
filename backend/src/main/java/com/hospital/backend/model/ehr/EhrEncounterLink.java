package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "ehr_encounter_links")
public class EhrEncounterLink {
    @Id
    private String id;

    @Indexed
    private String patientId;

    private String encounterId;
    private String sourceModule;
    private Instant occurredAtUtc;
    private String status;
}

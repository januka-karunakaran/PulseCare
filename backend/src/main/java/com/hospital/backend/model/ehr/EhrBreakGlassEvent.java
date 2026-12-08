package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "ehr_break_glass_events")
public class EhrBreakGlassEvent {
    @Id
    private String id;
    private String patientId;
    private String actorId;
    private String reason;
    private Instant expiresAtUtc;
    private boolean reviewed = false;
}

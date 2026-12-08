package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "ehr_provenance_records")
public class EhrProvenanceRecord {
    @Id
    private String id;
    private String targetResourceId;
    private String authorId;
    private String operation;
    private Instant recordedAtUtc = Instant.now();
    private boolean immutable = true;
}

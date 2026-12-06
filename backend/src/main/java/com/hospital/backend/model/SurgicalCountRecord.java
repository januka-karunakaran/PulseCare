package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "surgical_count_records")
public class SurgicalCountRecord {
    @Id
    private String id;
    @Indexed
    private String caseId;
    private String phase; // OPENING, CLOSING
    private String category; // INSTRUMENT, SPONGE, NEEDLE
    private int expectedCount;
    private int actualCount;
    private boolean discrepancy;
    private boolean resolved;
    private String resolutionNote;
    private String countedBy;
    private String witnessedBy;
    private Instant recordedAt;
}

package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "radiology_reading_assignments")
public class RadiologyReadingAssignment {
    @Id
    private String id;
    @Indexed(unique = true)
    private String studyInstanceUid;
    private String assignedRadiologistId;
    private String priority; // ROUTINE, URGENT, STAT
    private String status; // ASSIGNED, CLAIMED, COMPLETED
    private Instant assignedAt;
    @Version
    private Long version;
}

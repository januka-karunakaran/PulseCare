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
@Document(collection = "icu_nursing_tasks")
public class IcuNursingTask {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String title;
    private String assignedNurseId;
    private String status; // PENDING, ACKNOWLEDGED, COMPLETED
    private String completedBy;
    private Instant completedAt;
}

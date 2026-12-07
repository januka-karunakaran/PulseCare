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
@Document(collection = "icu_equipment_assignments")
public class IcuEquipmentAssignment {
    @Id
    private String id;
    @Indexed
    private String equipmentId;
    private String encounterId;
    private boolean active;
    private String assignedBy;
    private Instant assignedAt;
}

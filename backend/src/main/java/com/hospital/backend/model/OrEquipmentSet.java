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
@Document(collection = "or_equipment_sets")
public class OrEquipmentSet {
    @Id
    private String id;
    @Indexed(unique = true)
    private String setCode;
    private String name;
    private String sterilizationStatus; // HUMAN_VERIFIED_STERILE, NOT_VERIFIED, MAINTENANCE
    private String verifiedBy;
    private Instant verifiedAt;
}

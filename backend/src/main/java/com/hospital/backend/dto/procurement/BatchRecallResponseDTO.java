package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.RecallLevel;
import com.hospital.backend.enums.RecallStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchRecallResponseDTO {

    private String id;
    private String recallNumber;
    private String medicineId;
    private String medicineCode;
    private String medicineName;
    private String batchNumber;
    private String reason;
    private RecallLevel recallLevel;
    private RecallStatus status;
    private Double quarantinedQuantity;
    private String authorityReference;
    private String initiatedByUserId;
    private Instant initiatedAt;
    private Instant resolvedAt;
    private String resolutionNotes;
    private Instant createdAt;
}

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
@Document(collection = "pacu_recovery_records")
public class PacuRecoveryRecord {
    @Id
    private String id;
    @Indexed(unique = true)
    private String caseId;
    private String patientId;
    private String pacuBedId;
    private boolean activeInPacu;
    private boolean outpatient;
    private boolean clearedForTransfer;
    private String clinicalClearanceSignedBy;
    private Instant clearedAt;
    private String destinationBedId;
}

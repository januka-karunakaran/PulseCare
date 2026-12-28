package com.hospital.backend.model.interop;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "interop_reconciliation_conflicts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_recon_patient_idx", def = "{'patientId': 1, 'status': 1}")
})
public class ExternalReconciliationConflict {

    @Id
    private String id;

    private String patientId;

    private String sourceOrganizationId;

    private String resourceType;

    private String fieldName;

    private String internalValue;

    private String externalValue;

    private String status; // PENDING_REVIEW, RESOLVED_KEEP_INTERNAL, RESOLVED_ACCEPT_EXTERNAL, DISMISSED

    private String reviewedByUserId;

    private String reviewNotes;

    private Instant detectedAt;

    private Instant reviewedAt;
}

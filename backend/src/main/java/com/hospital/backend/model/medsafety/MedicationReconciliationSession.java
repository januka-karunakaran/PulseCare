package com.hospital.backend.model.medsafety;

import com.hospital.backend.enums.medsafety.MedicationDiscrepancyType;
import com.hospital.backend.enums.medsafety.ReconciliationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "med_safety_reconciliations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicationReconciliationSession {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private String encounterId;
    private String listSource; // PATIENT_REPORTED, IMPORTED, INPATIENT_ACTIVE
    private Instant listRecordedAt;
    private ReconciliationStatus status;

    @Builder.Default
    private List<MedicationIdentity> reportedMedications = new ArrayList<>();

    @Builder.Default
    private List<DiscrepancyItem> discrepancies = new ArrayList<>();

    private String initiatedByUserId;
    private Instant initiatedAt;
    private String signedOffByUserId;
    private Instant signedOffAt;
    private String signOffNotes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DiscrepancyItem {
        private String id;
        private MedicationDiscrepancyType type;
        private String medicationName;
        private String details;
        private boolean resolved;
        private String resolutionDecision;
    }
}

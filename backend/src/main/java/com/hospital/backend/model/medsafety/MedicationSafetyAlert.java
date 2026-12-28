package com.hospital.backend.model.medsafety;

import com.hospital.backend.enums.medsafety.MedSafetyAlertStatus;
import com.hospital.backend.enums.medsafety.MedSafetySeverity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "med_safety_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
    @CompoundIndex(name = "medsafety_alert_patient_status_idx", def = "{'patientId': 1, 'status': 1, 'createdAt': -1}")
})
public class MedicationSafetyAlert {

    @Id
    private String id;

    @Indexed(unique = true)
    private String triggerEventKey;

    private String patientId;
    private String encounterId;
    private String alertType; // ALLERGY_CONFLICT, DRUG_INTERACTION, DUPLICATE_MEDICATION, HIGH_RISK_MEDICATION
    private MedSafetySeverity severity;
    private MedSafetyAlertStatus status;

    private String summary;
    private String evidenceReference;
    private String knowledgeSource;

    private String pharmacistReviewedByUserId;
    private Instant pharmacistReviewedAt;
    private String pharmacistNotes;

    private String prescriberAcknowledgedByUserId;
    private Instant prescriberAcknowledgedAt;
    private String prescriberDecision;

    private String overriddenByUserId;
    private Instant overriddenAt;
    private String overrideReason;

    private String resolvedByUserId;
    private Instant resolvedAt;
    private String resolutionNotes;

    private Instant createdAt;
    private Instant updatedAt;

    @Builder.Default
    private List<AlertTransition> transitions = new ArrayList<>();

    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AlertTransition {
        private MedSafetyAlertStatus fromStatus;
        private MedSafetyAlertStatus toStatus;
        private String actorUserId;
        private String reason;
        private Instant occurredAt;
    }
}

package com.hospital.backend.model.cdss;

import com.hospital.backend.enums.cdss.CdssAlertStatus;
import com.hospital.backend.enums.cdss.CdssRiskLevel;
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

@Document(collection = "cdss_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
    @CompoundIndex(name = "cdss_alert_patient_status_idx", def = "{'patientId': 1, 'status': 1, 'createdAt': -1}"),
    @CompoundIndex(name = "cdss_alert_dept_status_idx", def = "{'department': 1, 'status': 1, 'createdAt': -1}")
})
public class CdssAlert {

    @Id
    private String id;

    @Indexed(unique = true)
    private String triggerEventKey; // e.g. "riskAssessmentId" to prevent duplicates

    private String riskAssessmentId;
    private String news2AssessmentId;
    private String patientId;
    private String encounterId;
    private String department;

    private String alertType; // e.g. NEWS2_DETERIORATION
    private CdssRiskLevel severity;
    private CdssAlertStatus status;
    private int news2Score;
    private String ruleVersion;

    private String assignedToUserId;
    private String assignedToTeam;
    private Instant assignedAt;

    private String acknowledgedByUserId;
    private Instant acknowledgedAt;
    private String acknowledgementNotes;

    private int escalationLevel;
    private String escalatedToTarget;
    private Instant escalatedAt;

    private String overriddenByUserId;
    private Instant overriddenAt;
    private String overrideReason;

    private String resolvedByUserId;
    private Instant resolvedAt;
    private String resolutionReason;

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
        private CdssAlertStatus fromStatus;
        private CdssAlertStatus toStatus;
        private String actorUserId;
        private String reason;
        private Instant occurredAt;
    }
}

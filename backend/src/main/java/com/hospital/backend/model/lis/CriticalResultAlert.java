package com.hospital.backend.model.lis;

import com.hospital.backend.enums.lis.LisCriticalAlertStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "lis_critical_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_crit_alert_status_idx", def = "{'status': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "lis_crit_alert_patient_idx", def = "{'patientId': 1, 'status': 1}")
})
public class CriticalResultAlert {

    @Id
    private String id;

    private String labResultId;

    private String labOrderId;

    private String patientId;

    private String testCode;

    private String ruleId;

    private Integer ruleVersion;

    private String ruleEvaluationState; // EVALUATED_CRITICAL, NOT_CRITICAL, NO_APPROVED_CRITICAL_RULE

    private String measuredValue;

    private String unit;

    private LisCriticalAlertStatus status;

    @Builder.Default
    private List<CommunicationAttempt> communicationAttempts = new ArrayList<>();

    private String acknowledgedByUserId;

    private Instant acknowledgedAt;

    private String acknowledgementNotes;

    @Builder.Default
    private Integer escalationLevel = 0;

    private String escalatedToUserId;

    private Instant escalatedAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CommunicationAttempt {
        private String recipientUserId;
        private String channel;
        private String outboxId;
        private String deliveryState; // QUEUED, DELIVERED, FAILED
        private String notes;
        private Instant attemptedAt;
    }
}

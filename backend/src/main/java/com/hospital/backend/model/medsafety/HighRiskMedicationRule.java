package com.hospital.backend.model.medsafety;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "med_safety_high_risk_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HighRiskMedicationRule {
    @Id
    private String id;
    @Indexed
    private String genericNameNormalized;
    private String riskCategory; // e.g. ISMP_HIGH_ALERT_ANTICOAGULANT
    private String ruleVersion;
    private String sourceReference;
    private boolean active;
    private boolean clinicallyApproved;
    private String approvedByUserId;
    private Instant approvedAt;
}

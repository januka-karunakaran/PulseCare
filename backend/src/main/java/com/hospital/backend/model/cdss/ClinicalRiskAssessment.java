package com.hospital.backend.model.cdss;

import com.hospital.backend.enums.cdss.CdssRiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "cdss_risk_assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
    @CompoundIndex(name = "risk_patient_assessed_idx", def = "{'patientId': 1, 'assessedAt': -1}"),
    @CompoundIndex(name = "risk_dept_level_idx", def = "{'department': 1, 'riskLevel': 1, 'assessedAt': -1}")
})
public class ClinicalRiskAssessment {

    @Id
    private String id;

    private String news2AssessmentId;
    private String observationId;
    private String patientId;
    private String encounterId;
    private String department;

    private int totalScore;
    private CdssRiskLevel riskLevel;
    private String ruleVersion;

    private String assessedByUserId;
    private Instant assessedAt;
    private String disclaimer;
}

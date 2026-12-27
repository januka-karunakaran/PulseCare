package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssAlertStatus;
import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.model.cdss.ClinicalRiskAssessment;
import com.hospital.backend.repository.cdss.CdssAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CdssAlertGenerationService {

    private final CdssAlertRepository alertRepository;

    public Optional<CdssAlert> generateForAssessment(ClinicalRiskAssessment assessment) {
        if (assessment == null || assessment.getRiskLevel() == CdssRiskLevel.LOW) {
            return Optional.empty();
        }
        String triggerKey = "NEWS2_RISK_" + assessment.getId();
        Optional<CdssAlert> existing = alertRepository.findByTriggerEventKey(triggerKey);
        if (existing.isPresent()) {
            return existing;
        }

        Instant now = Instant.now();
        CdssAlert alert = CdssAlert.builder()
                .triggerEventKey(triggerKey)
                .riskAssessmentId(assessment.getId())
                .news2AssessmentId(assessment.getNews2AssessmentId())
                .patientId(assessment.getPatientId())
                .encounterId(assessment.getEncounterId())
                .department(assessment.getDepartment())
                .alertType("NEWS2_DETERIORATION")
                .severity(assessment.getRiskLevel())
                .status(CdssAlertStatus.OPEN)
                .news2Score(assessment.getTotalScore())
                .ruleVersion(assessment.getRuleVersion())
                .escalationLevel(0)
                .createdAt(now)
                .updatedAt(now)
                .transitions(List.of(CdssAlert.AlertTransition.builder()
                        .fromStatus(null)
                        .toStatus(CdssAlertStatus.OPEN)
                        .actorUserId(assessment.getAssessedByUserId())
                        .reason("Triggered by NEWS2 risk level " + assessment.getRiskLevel())
                        .occurredAt(now)
                        .build()))
                .build();

        return Optional.of(alertRepository.save(alert));
    }
}

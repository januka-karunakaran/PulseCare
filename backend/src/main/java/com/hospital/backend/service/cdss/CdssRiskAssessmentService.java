package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.enums.cdss.CdssRuleStatus;
import com.hospital.backend.model.ClinicalObservation;
import com.hospital.backend.model.cdss.CdssClinicalSafetyConstants;
import com.hospital.backend.model.cdss.ClinicalRiskAssessment;
import com.hospital.backend.model.cdss.News2Assessment;
import com.hospital.backend.model.cdss.News2RuleDefinition;
import com.hospital.backend.repository.cdss.ClinicalRiskAssessmentRepository;
import com.hospital.backend.repository.cdss.News2AssessmentRepository;
import com.hospital.backend.repository.cdss.News2RuleDefinitionRepository;
import com.hospital.backend.service.cdss.news2.News2CalculationEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CdssRiskAssessmentService {

    private final News2RuleDefinitionRepository ruleRepository;
    private final News2CalculationEngine calculationEngine;
    private final News2AssessmentRepository news2AssessmentRepository;
    private final CdssRiskClassifier riskClassifier;
    private final ClinicalRiskAssessmentRepository riskAssessmentRepository;

    public ClinicalRiskAssessment assessAndRecord(ClinicalObservation observation, String userId) {
        News2RuleDefinition activeRule = ruleRepository
                .findFirstByStatusOrderByApprovedAtDesc(CdssRuleStatus.ACTIVE)
                .orElse(null);

        News2Assessment news2 = news2AssessmentRepository.save(
                calculationEngine.calculate(observation, activeRule, userId));
        CdssRiskLevel riskLevel = riskClassifier.classify(news2, activeRule);

        ClinicalRiskAssessment risk = ClinicalRiskAssessment.builder()
                .news2AssessmentId(news2.getId())
                .observationId(observation.getId())
                .patientId(observation.getPatientId())
                .encounterId(observation.getEncounterId())
                .department(observation.getDepartment())
                .totalScore(news2.getTotalScore())
                .riskLevel(riskLevel)
                .ruleVersion(news2.getRuleVersion())
                .assessedByUserId(userId)
                .assessedAt(Instant.now())
                .disclaimer(CdssClinicalSafetyConstants.DECISION_SUPPORT_DISCLAIMER)
                .build();

        return riskAssessmentRepository.save(risk);
    }

    public List<ClinicalRiskAssessment> getPatientHistory(String patientId) {
        return riskAssessmentRepository.findByPatientIdOrderByAssessedAtDesc(patientId);
    }
}

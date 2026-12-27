package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.model.ClinicalObservation;
import com.hospital.backend.model.cdss.CdssClinicalSafetyConstants;
import com.hospital.backend.model.cdss.News2Assessment;
import com.hospital.backend.model.cdss.News2RuleDefinition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class News2CalculationEngine {

    private final News2RespiratoryScorer respiratoryScorer;
    private final News2OxygenSaturationScorer spo2Scorer;
    private final News2SupplementalOxygenScorer o2Scorer;
    private final News2BloodPressureScorer bpScorer;
    private final News2PulseRateScorer pulseScorer;
    private final News2TemperatureScorer temperatureScorer;
    private final News2ConsciousnessScorer consciousnessScorer;

    public News2Assessment calculate(ClinicalObservation obs, News2RuleDefinition rule, String userId) {
        int rrScore = respiratoryScorer.score(obs.getRespiratoryRate());
        int spo2Score = spo2Scorer.score(obs.getOxygenSaturation(), obs.getOxygenSaturationScale(), obs.getSupplementalOxygen());
        int o2Score = o2Scorer.score(obs.getSupplementalOxygen());
        int bpScore = bpScorer.score(obs.getSystolicBp());
        int hrScore = pulseScorer.score(obs.getHeartRate());
        int tempScore = temperatureScorer.scoreCelsius(obs.getTemperature());
        int cScore = consciousnessScorer.score(obs.getConsciousnessLevel());

        int total = rrScore + spo2Score + o2Score + bpScore + hrScore + tempScore + cScore;
        boolean extremeSingle = rrScore == 3 || spo2Score == 3 || bpScore == 3 || hrScore == 3 || tempScore == 3 || cScore == 3;

        String ruleVersion = rule != null ? rule.getRuleVersion() : "NEWS2-RCP-2017-DEFAULT";
        String specRef = rule != null && rule.getSpecificationReference() != null
                ? rule.getSpecificationReference()
                : CdssClinicalSafetyConstants.DEFAULT_NEWS2_SPEC_REFERENCE;
        boolean approved = rule != null && rule.isClinicallyApproved();

        return News2Assessment.builder()
                .observationId(obs.getId())
                .patientId(obs.getPatientId())
                .encounterId(obs.getEncounterId())
                .department(obs.getDepartment())
                .ruleVersion(ruleVersion)
                .specificationReference(specRef)
                .ruleClinicallyApproved(approved)
                .respiratoryRate(obs.getRespiratoryRate())
                .oxygenSaturation(obs.getOxygenSaturation())
                .oxygenSaturationScale(obs.getOxygenSaturationScale())
                .supplementalOxygen(obs.getSupplementalOxygen())
                .systolicBp(obs.getSystolicBp())
                .pulseRate(obs.getHeartRate())
                .temperatureCelsius(obs.getTemperature())
                .consciousnessLevel(obs.getConsciousnessLevel())
                .respiratoryScore(rrScore)
                .spo2Score(spo2Score)
                .supplementalOxygenScore(o2Score)
                .systolicBpScore(bpScore)
                .pulseScore(hrScore)
                .temperatureScore(tempScore)
                .consciousnessScore(cScore)
                .totalScore(total)
                .hasExtremeSingleParameter(extremeSingle)
                .calculatedByUserId(userId)
                .calculatedAt(Instant.now())
                .disclaimer(CdssClinicalSafetyConstants.DECISION_SUPPORT_DISCLAIMER)
                .build();
    }
}

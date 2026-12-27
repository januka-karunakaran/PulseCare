package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.enums.cdss.CdssRuleStatus;
import com.hospital.backend.enums.cdss.ConsciousnessLevel;
import com.hospital.backend.enums.cdss.OxygenSaturationScale;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.ClinicalObservation;
import com.hospital.backend.model.cdss.News2Assessment;
import com.hospital.backend.model.cdss.News2RuleDefinition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class News2CalculationEngineTest {

    private final News2CalculationEngine engine = new News2CalculationEngine(
            new News2RespiratoryScorer(),
            new News2OxygenSaturationScorer(),
            new News2SupplementalOxygenScorer(),
            new News2BloodPressureScorer(),
            new News2PulseRateScorer(),
            new News2TemperatureScorer(),
            new News2ConsciousnessScorer()
    );

    @Test
    void calculatesZeroScoreForNormalPhysiology() {
        ClinicalObservation obs = ClinicalObservation.builder()
                .id("obs-1").patientId("pat-1").encounterId("enc-1")
                .respiratoryRate(16).oxygenSaturation(98).oxygenSaturationScale(OxygenSaturationScale.SCALE_1)
                .supplementalOxygen(false).systolicBp(120).heartRate(72)
                .temperature(36.8).consciousnessLevel(ConsciousnessLevel.ALERT)
                .build();
        News2RuleDefinition rule = News2RuleDefinition.builder()
                .ruleVersion("NEWS2-RCP-2017-v1").status(CdssRuleStatus.ACTIVE).clinicallyApproved(true).build();

        News2Assessment result = engine.calculate(obs, rule, "doc-1");
        assertEquals(0, result.getTotalScore());
        assertFalse(result.isHasExtremeSingleParameter());
        assertEquals("NEWS2-RCP-2017-v1", result.getRuleVersion());
    }

    @Test
    void flagsSingleExtremeParameterAndCalculatesHighScore() {
        ClinicalObservation obs = ClinicalObservation.builder()
                .id("obs-2").patientId("pat-2")
                .respiratoryRate(26)       // 3
                .oxygenSaturation(90)      // 3 (Scale 1)
                .oxygenSaturationScale(OxygenSaturationScale.SCALE_1)
                .supplementalOxygen(true)  // 2
                .systolicBp(88)            // 3
                .heartRate(132)            // 3
                .temperature(39.2)         // 2
                .consciousnessLevel(ConsciousnessLevel.CONFUSION) // 3
                .build();

        News2Assessment result = engine.calculate(obs, null, "doc-1");
        assertEquals(19, result.getTotalScore());
        assertTrue(result.isHasExtremeSingleParameter());
        assertFalse(result.isRuleClinicallyApproved());
    }

    @Test
    void rejectsIncompleteObservationWithoutSilentDefaults() {
        ClinicalObservation incomplete = ClinicalObservation.builder()
                .patientId("pat-3").respiratoryRate(16).oxygenSaturation(96)
                .oxygenSaturationScale(OxygenSaturationScale.SCALE_1)
                .supplementalOxygen(false).systolicBp(120).heartRate(75).temperature(37.0)
                .consciousnessLevel(null)
                .build();
        assertThrows(BadRequestException.class, () -> engine.calculate(incomplete, null, "doc-1"));
    }
}

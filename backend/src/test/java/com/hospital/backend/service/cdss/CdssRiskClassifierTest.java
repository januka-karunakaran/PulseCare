package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.model.cdss.News2Assessment;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CdssRiskClassifierTest {

    private final CdssRiskClassifier classifier = new CdssRiskClassifier();

    @Test
    void classifiesNews2RiskLevelsAccurately() {
        assertEquals(CdssRiskLevel.LOW, classifier.classify(
                News2Assessment.builder().totalScore(4).hasExtremeSingleParameter(false).build(), null));
        assertEquals(CdssRiskLevel.LOW_MEDIUM, classifier.classify(
                News2Assessment.builder().totalScore(3).hasExtremeSingleParameter(true).build(), null));
        assertEquals(CdssRiskLevel.MEDIUM, classifier.classify(
                News2Assessment.builder().totalScore(5).hasExtremeSingleParameter(false).build(), null));
        assertEquals(CdssRiskLevel.HIGH, classifier.classify(
                News2Assessment.builder().totalScore(7).hasExtremeSingleParameter(true).build(), null));
    }
}

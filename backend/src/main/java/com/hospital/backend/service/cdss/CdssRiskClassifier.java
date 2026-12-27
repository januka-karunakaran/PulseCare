package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.model.cdss.News2Assessment;
import com.hospital.backend.model.cdss.News2RuleDefinition;
import org.springframework.stereotype.Component;

@Component
public class CdssRiskClassifier {

    public CdssRiskLevel classify(News2Assessment assessment, News2RuleDefinition rule) {
        int highThreshold = rule != null && rule.getHighThreshold() > 0 ? rule.getHighThreshold() : 7;
        int mediumThreshold = rule != null && rule.getMediumThreshold() > 0 ? rule.getMediumThreshold() : 5;

        int total = assessment.getTotalScore();
        if (total >= highThreshold) {
            return CdssRiskLevel.HIGH;
        }
        if (total >= mediumThreshold) {
            return CdssRiskLevel.MEDIUM;
        }
        if (assessment.isHasExtremeSingleParameter()) {
            return CdssRiskLevel.LOW_MEDIUM;
        }
        return CdssRiskLevel.LOW;
    }
}

package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.enums.cdss.ConsciousnessLevel;
import com.hospital.backend.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class News2ConsciousnessScorer {

    public int score(ConsciousnessLevel level) {
        if (level == null) {
            throw new BadRequestException("Consciousness level (ACVPU) is required; missing input cannot be treated as ALERT");
        }
        return level == ConsciousnessLevel.ALERT ? 0 : 3;
    }
}

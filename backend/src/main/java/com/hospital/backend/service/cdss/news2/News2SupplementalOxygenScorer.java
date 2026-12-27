package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class News2SupplementalOxygenScorer {

    public int score(Boolean onSupplementalOxygen) {
        if (onSupplementalOxygen == null) {
            throw new BadRequestException("Supplemental oxygen status (true/false) is required for NEWS2 scoring");
        }
        return onSupplementalOxygen ? 2 : 0;
    }
}

package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.enums.cdss.OxygenSaturationScale;
import com.hospital.backend.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class News2OxygenSaturationScorer {

    public int score(Integer spo2, OxygenSaturationScale scale, Boolean onSupplementalOxygen) {
        if (spo2 == null) {
            throw new BadRequestException("Oxygen saturation (SpO2) is required");
        }
        if (scale == null) {
            throw new BadRequestException("Explicit OxygenSaturationScale (SCALE_1 or SCALE_2_HYPERCAPNIC) is required");
        }
        if (spo2 < 40 || spo2 > 100) {
            throw new BadRequestException("SpO2 out of valid range (40-100)");
        }

        if (scale == OxygenSaturationScale.SCALE_1) {
            if (spo2 <= 91) return 3;
            if (spo2 <= 93) return 2;
            if (spo2 <= 95) return 1;
            return 0;
        }

        // SCALE_2_HYPERCAPNIC requires explicit supplemental oxygen status when SpO2 >= 93
        if (spo2 <= 83) return 3;
        if (spo2 <= 85) return 2;
        if (spo2 <= 87) return 1;
        if (spo2 <= 92) return 0;

        if (onSupplementalOxygen == null) {
            throw new BadRequestException("supplementalOxygen must be explicitly specified for Scale 2 when SpO2 >= 93");
        }
        if (!onSupplementalOxygen) {
            return 0;
        }
        if (spo2 <= 94) return 1;
        if (spo2 <= 96) return 2;
        return 3;
    }
}

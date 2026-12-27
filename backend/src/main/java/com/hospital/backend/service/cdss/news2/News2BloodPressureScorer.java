package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class News2BloodPressureScorer {

    public int score(Integer systolicBp) {
        if (systolicBp == null) {
            throw new BadRequestException("Systolic BP is required for NEWS2 scoring");
        }
        if (systolicBp < 30 || systolicBp > 320) {
            throw new BadRequestException("Systolic BP out of valid range (30-320 mmHg)");
        }
        if (systolicBp <= 90) return 3;
        if (systolicBp <= 100) return 2;
        if (systolicBp <= 110) return 1;
        if (systolicBp <= 219) return 0;
        return 3;
    }
}

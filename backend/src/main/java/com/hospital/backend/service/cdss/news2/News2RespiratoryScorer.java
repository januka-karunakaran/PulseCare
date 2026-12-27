package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class News2RespiratoryScorer {

    public int score(Integer respiratoryRate) {
        if (respiratoryRate == null) {
            throw new BadRequestException("Respiratory rate is required for NEWS2 scoring");
        }
        if (respiratoryRate < 2 || respiratoryRate > 100) {
            throw new BadRequestException("Respiratory rate out of valid range (2-100)");
        }
        if (respiratoryRate <= 8) return 3;
        if (respiratoryRate <= 11) return 1;
        if (respiratoryRate <= 20) return 0;
        if (respiratoryRate <= 24) return 2;
        return 3;
    }
}

package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class News2PulseRateScorer {

    public int score(Integer pulseRate) {
        if (pulseRate == null) {
            throw new BadRequestException("Pulse rate is required for NEWS2 scoring");
        }
        if (pulseRate < 15 || pulseRate > 300) {
            throw new BadRequestException("Pulse rate out of valid range (15-300 bpm)");
        }
        if (pulseRate <= 40) return 3;
        if (pulseRate <= 50) return 1;
        if (pulseRate <= 90) return 0;
        if (pulseRate <= 110) return 1;
        if (pulseRate <= 130) return 2;
        return 3;
    }
}

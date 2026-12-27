package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class News2TemperatureScorer {

    public int scoreCelsius(Double tempC) {
        if (tempC == null || tempC.isNaN() || tempC.isInfinite()) {
            throw new BadRequestException("Temperature (C) is required for NEWS2 scoring");
        }
        if (tempC < 25.0 || tempC > 46.0) {
            throw new BadRequestException("Temperature out of valid range (25.0-46.0 C)");
        }
        if (tempC <= 35.0) return 3;
        if (tempC <= 36.0) return 1;
        if (tempC <= 38.0) return 0;
        if (tempC <= 39.0) return 1;
        return 2;
    }

    public double fahrenheitToCelsius(double tempF) {
        return (tempF - 32.0) * 5.0 / 9.0;
    }
}

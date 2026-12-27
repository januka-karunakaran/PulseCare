package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class News2TemperatureScorerTest {

    private final News2TemperatureScorer scorer = new News2TemperatureScorer();

    @Test
    void scoresOfficialNews2TemperatureBoundaries() {
        assertEquals(3, scorer.scoreCelsius(35.0));
        assertEquals(1, scorer.scoreCelsius(35.1));
        assertEquals(1, scorer.scoreCelsius(36.0));
        assertEquals(0, scorer.scoreCelsius(36.1));
        assertEquals(0, scorer.scoreCelsius(38.0));
        assertEquals(1, scorer.scoreCelsius(38.1));
        assertEquals(1, scorer.scoreCelsius(39.0));
        assertEquals(2, scorer.scoreCelsius(39.1));
    }

    @Test
    void convertsFahrenheitAndRejectsInvalidValues() {
        assertEquals(37.0, scorer.fahrenheitToCelsius(98.6), 0.01);
        assertThrows(BadRequestException.class, () -> scorer.scoreCelsius(null));
        assertThrows(BadRequestException.class, () -> scorer.scoreCelsius(20.0));
        assertThrows(BadRequestException.class, () -> scorer.scoreCelsius(50.0));
    }
}

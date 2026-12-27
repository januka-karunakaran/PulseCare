package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class News2PulseRateScorerTest {

    private final News2PulseRateScorer scorer = new News2PulseRateScorer();

    @Test
    void scoresOfficialNews2PulseBoundaries() {
        assertEquals(3, scorer.score(40));
        assertEquals(1, scorer.score(41));
        assertEquals(1, scorer.score(50));
        assertEquals(0, scorer.score(51));
        assertEquals(0, scorer.score(90));
        assertEquals(1, scorer.score(91));
        assertEquals(1, scorer.score(110));
        assertEquals(2, scorer.score(111));
        assertEquals(2, scorer.score(130));
        assertEquals(3, scorer.score(131));
    }

    @Test
    void rejectsInvalidPulseRate() {
        assertThrows(BadRequestException.class, () -> scorer.score(null));
        assertThrows(BadRequestException.class, () -> scorer.score(10));
        assertThrows(BadRequestException.class, () -> scorer.score(310));
    }
}

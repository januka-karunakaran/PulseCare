package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class News2SupplementalOxygenScorerTest {

    private final News2SupplementalOxygenScorer scorer = new News2SupplementalOxygenScorer();

    @Test
    void scoresRoomAirAndSupplementalOxygen() {
        assertEquals(0, scorer.score(false));
        assertEquals(2, scorer.score(true));
    }

    @Test
    void rejectsNullStatus() {
        assertThrows(BadRequestException.class, () -> scorer.score(null));
    }
}

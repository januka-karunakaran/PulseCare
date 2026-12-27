package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class News2RespiratoryScorerTest {

    private final News2RespiratoryScorer scorer = new News2RespiratoryScorer();

    @Test
    void scoresOfficialNews2RespiratoryRateBoundaries() {
        assertEquals(3, scorer.score(8));
        assertEquals(1, scorer.score(9));
        assertEquals(1, scorer.score(11));
        assertEquals(0, scorer.score(12));
        assertEquals(0, scorer.score(20));
        assertEquals(2, scorer.score(21));
        assertEquals(2, scorer.score(24));
        assertEquals(3, scorer.score(25));
    }

    @Test
    void rejectsNullOrInvalidRespiratoryRate() {
        assertThrows(BadRequestException.class, () -> scorer.score(null));
        assertThrows(BadRequestException.class, () -> scorer.score(1));
        assertThrows(BadRequestException.class, () -> scorer.score(101));
    }
}

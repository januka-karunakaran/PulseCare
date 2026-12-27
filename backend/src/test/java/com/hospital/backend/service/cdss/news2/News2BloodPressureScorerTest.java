package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class News2BloodPressureScorerTest {

    private final News2BloodPressureScorer scorer = new News2BloodPressureScorer();

    @Test
    void scoresOfficialNews2SystolicBpBoundaries() {
        assertEquals(3, scorer.score(90));
        assertEquals(2, scorer.score(91));
        assertEquals(2, scorer.score(100));
        assertEquals(1, scorer.score(101));
        assertEquals(1, scorer.score(110));
        assertEquals(0, scorer.score(111));
        assertEquals(0, scorer.score(219));
        assertEquals(3, scorer.score(220));
    }

    @Test
    void rejectsInvalidSystolicBp() {
        assertThrows(BadRequestException.class, () -> scorer.score(null));
        assertThrows(BadRequestException.class, () -> scorer.score(20));
        assertThrows(BadRequestException.class, () -> scorer.score(350));
    }
}

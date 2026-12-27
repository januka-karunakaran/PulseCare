package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.enums.cdss.ConsciousnessLevel;
import com.hospital.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class News2ConsciousnessScorerTest {

    private final News2ConsciousnessScorer scorer = new News2ConsciousnessScorer();

    @Test
    void scoresAcvpuLevels() {
        assertEquals(0, scorer.score(ConsciousnessLevel.ALERT));
        assertEquals(3, scorer.score(ConsciousnessLevel.CONFUSION));
        assertEquals(3, scorer.score(ConsciousnessLevel.VOICE));
        assertEquals(3, scorer.score(ConsciousnessLevel.PAIN));
        assertEquals(3, scorer.score(ConsciousnessLevel.UNRESPONSIVE));
    }

    @Test
    void rejectsMissingConsciousnessLevel() {
        assertThrows(BadRequestException.class, () -> scorer.score(null));
    }
}

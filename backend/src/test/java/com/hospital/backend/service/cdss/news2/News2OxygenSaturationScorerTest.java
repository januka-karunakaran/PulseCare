package com.hospital.backend.service.cdss.news2;

import com.hospital.backend.enums.cdss.OxygenSaturationScale;
import com.hospital.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class News2OxygenSaturationScorerTest {

    private final News2OxygenSaturationScorer scorer = new News2OxygenSaturationScorer();

    @Test
    void scoresScale1Boundaries() {
        assertEquals(3, scorer.score(91, OxygenSaturationScale.SCALE_1, false));
        assertEquals(2, scorer.score(92, OxygenSaturationScale.SCALE_1, false));
        assertEquals(2, scorer.score(93, OxygenSaturationScale.SCALE_1, false));
        assertEquals(1, scorer.score(94, OxygenSaturationScale.SCALE_1, false));
        assertEquals(1, scorer.score(95, OxygenSaturationScale.SCALE_1, false));
        assertEquals(0, scorer.score(96, OxygenSaturationScale.SCALE_1, false));
    }

    @Test
    void scoresScale2HypercapnicBoundaries() {
        assertEquals(3, scorer.score(83, OxygenSaturationScale.SCALE_2_HYPERCAPNIC, true));
        assertEquals(2, scorer.score(85, OxygenSaturationScale.SCALE_2_HYPERCAPNIC, true));
        assertEquals(1, scorer.score(87, OxygenSaturationScale.SCALE_2_HYPERCAPNIC, true));
        assertEquals(0, scorer.score(88, OxygenSaturationScale.SCALE_2_HYPERCAPNIC, true));
        assertEquals(0, scorer.score(95, OxygenSaturationScale.SCALE_2_HYPERCAPNIC, false));
        assertEquals(1, scorer.score(94, OxygenSaturationScale.SCALE_2_HYPERCAPNIC, true));
        assertEquals(2, scorer.score(96, OxygenSaturationScale.SCALE_2_HYPERCAPNIC, true));
        assertEquals(3, scorer.score(97, OxygenSaturationScale.SCALE_2_HYPERCAPNIC, true));
    }

    @Test
    void rejectsMissingScale() {
        assertThrows(BadRequestException.class, () -> scorer.score(96, null, false));
    }
}

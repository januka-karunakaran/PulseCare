package com.hospital.backend.service.ehr;

import com.hospital.backend.dto.ehr.EhrObservationTrendDTO;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EhrObservationTrendServiceTest {
    private final EhrObservationTrendService service = new EhrObservationTrendService();

    @Test
    void preservesManualNotLiveProvenance() {
        EhrObservationTrendDTO dto = service.normalizeManualObservation("HR", "72", "bpm", Instant.now());
        assertEquals("MANUAL_NOT_LIVE", dto.provenance());
    }
}

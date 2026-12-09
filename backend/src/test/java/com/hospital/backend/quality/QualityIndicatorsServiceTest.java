package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.quality.QualityIndicatorsService;
import org.junit.jupiter.api.Test;

class QualityIndicatorsServiceTest {

    @Test
    void labelsInsufficientDataAndNeverClaimsAccreditation() {
        QualityIndicatorsService service = new QualityIndicatorsService();
        var summary = service.buildGovernanceSummary(3, 1, false);
        assertEquals("INSUFFICIENT_SOURCE_DATA", summary.get("dataStatus"));
        assertEquals(false, summary.get("accreditationComplianceClaimed"));
    }
}

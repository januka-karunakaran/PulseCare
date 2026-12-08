package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EhrAcuteCareSummaryServiceTest {
    private final EhrAcuteCareSummaryService service = new EhrAcuteCareSummaryService();

    @Test
    void marksMissingSourcesUnavailable() {
        Map<String, String> summary = service.summarizeSources(true, false, false);
        assertEquals("AVAILABLE", summary.get("SURGERY"));
        assertEquals("UNAVAILABLE", summary.get("ED"));
    }
}

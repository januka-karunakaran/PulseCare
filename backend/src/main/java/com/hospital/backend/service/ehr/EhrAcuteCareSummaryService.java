package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EhrAcuteCareSummaryService {

    public Map<String, String> summarizeSources(boolean hasSurgery, boolean hasEd, boolean hasIcu) {
        return Map.of(
            "SURGERY", hasSurgery ? "AVAILABLE" : "UNAVAILABLE",
            "ED", hasEd ? "AVAILABLE" : "UNAVAILABLE",
            "ICU", hasIcu ? "AVAILABLE" : "UNAVAILABLE"
        );
    }
}

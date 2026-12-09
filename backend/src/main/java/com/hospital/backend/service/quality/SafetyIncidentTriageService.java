package com.hospital.backend.service.quality;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class SafetyIncidentTriageService {

    public Map<String, String> confirmSeverity(String incidentId, String initialSeverity, String confirmedSeverity, String reviewerId) {
        if (reviewerId == null || reviewerId.isBlank()) {
            throw new SecurityException("Authorized human reviewer is required to confirm severity");
        }
        return Map.of(
                "incidentId", incidentId,
                "initialSeverity", initialSeverity,
                "confirmedSeverity", confirmedSeverity,
                "reviewerId", reviewerId
        );
    }
}

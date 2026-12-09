package com.hospital.backend.service.quality;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class QualityIndicatorsService {

    public Map<String, Object> buildGovernanceSummary(int openIncidents, int overdueCapas, boolean sourceDataComplete) {
        return Map.of(
                "openIncidents", openIncidents,
                "overdueCapas", overdueCapas,
                "dataStatus", sourceDataComplete ? "COMPLETE" : "INSUFFICIENT_SOURCE_DATA",
                "accreditationComplianceClaimed", false
        );
    }
}

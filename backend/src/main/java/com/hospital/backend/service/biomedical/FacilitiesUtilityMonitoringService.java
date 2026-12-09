package com.hospital.backend.service.biomedical;

import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class FacilitiesUtilityMonitoringService {

    public Map<String, Object> recordManualReading(String utilityCategory, String readingValue, String operatorId) {
        return Map.of(
                "utilityCategory", utilityCategory,
                "readingValue", readingValue,
                "operatorId", operatorId,
                "source", "MANUAL_NOT_LIVE",
                "iotTelemetryStatus", "NOT_CONFIGURED",
                "recordedAtUtc", Instant.now().toString()
        );
    }
}

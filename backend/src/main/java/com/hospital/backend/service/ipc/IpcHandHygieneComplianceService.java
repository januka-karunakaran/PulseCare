package com.hospital.backend.service.ipc;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class IpcHandHygieneComplianceService {

    public Map<String, Object> calculateCompliance(int opportunitiesObserved, int compliantObservations) {
        if (opportunitiesObserved <= 0) {
            return Map.of("status", "INSUFFICIENT_DATA", "opportunitiesObserved", 0);
        }
        if (compliantObservations < 0 || compliantObservations > opportunitiesObserved) {
            throw new IllegalArgumentException("Invalid compliant observations count");
        }
        BigDecimal rate = BigDecimal.valueOf(compliantObservations)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(opportunitiesObserved), 2, RoundingMode.HALF_UP);
        return Map.of(
                "status", "COMPUTED",
                "opportunitiesObserved", opportunitiesObserved,
                "compliantObservations", compliantObservations,
                "compliancePercent", rate
        );
    }
}

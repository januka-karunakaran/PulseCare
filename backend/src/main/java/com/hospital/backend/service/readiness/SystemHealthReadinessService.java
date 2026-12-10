package com.hospital.backend.service.readiness;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class SystemHealthReadinessService {

    public Map<String, String> evaluateReadiness(boolean databaseUp) {
        return Map.of(
                "liveness", "UP",
                "readiness", databaseUp ? "UP" : "DOWN",
                "optionalExternalProviders", "NOT_CONFIGURED"
        );
    }
}

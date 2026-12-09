package com.hospital.backend.service.support;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class SupportSlaTrackingService {

    public Map<String, Object> summarizeSla(Integer openRequests, Integer overdueRequests) {
        if (openRequests == null || overdueRequests == null) {
            return Map.of("status", "DATA_UNAVAILABLE");
        }
        return Map.of(
                "status", "COMPUTED",
                "openRequests", openRequests,
                "overdueRequests", overdueRequests
        );
    }
}

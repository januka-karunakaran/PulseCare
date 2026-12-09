package com.hospital.backend.service.support;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class InternalPatientTransportService {

    public Map<String, String> completeTransport(String requestId, String handoverStaffId) {
        if (handoverStaffId == null || handoverStaffId.isBlank()) {
            throw new IllegalStateException("Handover confirmation required to complete patient transport");
        }
        return Map.of(
                "requestId", requestId,
                "status", "COMPLETED_HANDOVER_CONFIRMED",
                "handoverStaffId", handoverStaffId
        );
    }
}

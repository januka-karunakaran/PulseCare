package com.hospital.backend.service.portal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalDashboardService {

    private final PatientPortalLinkingService linkingService;

    public Map<String, Object> getDashboardSummary(String principalId, String patientId, String facilityId) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        return Map.of(
                "patientId", patientId,
                "facilityId", facilityId,
                "timezone", "Asia/Colombo",
                "generatedAtUtc", Instant.now().toString(),
                "outstandingBalanceLkr", BigDecimal.ZERO,
                "videoProviderStatus", "NOT_CONFIGURED",
                "outboundChannelStatus", "NOT_CONFIGURED",
                "emergencyNotice", "This portal is NOT an emergency or instant-response service."
        );
    }
}

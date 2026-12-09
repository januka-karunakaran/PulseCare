package com.hospital.backend.service.portal;

import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalAppointmentAvailabilityService {

    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Colombo");
    private final PatientPortalLinkingService linkingService;

    public Map<String, Object> listAvailableSlots(
            String principalId,
            String patientId,
            String facilityId,
            List<Map<String, String>> authoritativeSlots) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        List<Map<String, String>> openSlots = authoritativeSlots.stream()
                .filter(s -> "OPEN".equalsIgnoreCase(s.get("status")))
                .toList();
        return Map.of(
                "facilityId", facilityId,
                "timezone", DEFAULT_ZONE.getId(),
                "slots", openSlots
        );
    }
}

package com.hospital.backend.service.portal;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalEhrSummaryService {

    private final PatientPortalLinkingService linkingService;

    public List<Map<String, String>> filterPatientVisibleRecords(
            String principalId,
            String patientId,
            String facilityId,
            List<Map<String, String>> rawRecords) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        return rawRecords.stream()
                .filter(r -> "SIGNED".equalsIgnoreCase(r.get("status")))
                .filter(r -> "true".equalsIgnoreCase(r.getOrDefault("releasedToPatient", "false")))
                .filter(r -> !"true".equalsIgnoreCase(r.getOrDefault("staffOnly", "false")))
                .toList();
    }
}

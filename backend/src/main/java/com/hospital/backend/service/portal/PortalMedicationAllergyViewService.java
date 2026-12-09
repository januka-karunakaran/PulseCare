package com.hospital.backend.service.portal;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalMedicationAllergyViewService {

    private final PatientPortalLinkingService linkingService;

    public Map<String, Object> getReadOnlyMedicationSummary(
            String principalId,
            String patientId,
            String facilityId,
            List<Map<String, String>> releasedPrescriptions,
            List<Map<String, String>> allergies) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        return Map.of(
                "patientId", patientId,
                "readOnly", true,
                "autoRenewalSupported", false,
                "retrievedAtUtc", Instant.now().toString(),
                "prescriptions", releasedPrescriptions,
                "allergies", allergies
        );
    }
}

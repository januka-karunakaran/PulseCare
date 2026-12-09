package com.hospital.backend.service.portal;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalPostVisitSummaryService {

    private final PatientPortalLinkingService linkingService;

    public Map<String, Object> getReleasedPostVisitSummary(
            String principalId,
            String patientId,
            String facilityId,
            String encounterId,
            boolean clinicianSigned,
            String followUpInstructions) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        if (!clinicianSigned) {
            throw new SecurityException("Post-visit summary is not yet signed by a clinician");
        }
        return Map.of(
                "encounterId", encounterId,
                "patientId", patientId,
                "clinicianSigned", true,
                "followUpInstructions", followUpInstructions == null ? "" : followUpInstructions,
                "automatedRecommendations", false
        );
    }
}

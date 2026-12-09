package com.hospital.backend.service.portal;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalResultsReleaseService {

    private final PatientPortalLinkingService linkingService;

    public Map<String, Object> getReleasedResultMetadata(
            String principalId,
            String patientId,
            String facilityId,
            String resultId,
            boolean releasedByClinician) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        if (!releasedByClinician) {
            throw new SecurityException("Result is pending clinician release");
        }
        return Map.of(
                "resultId", resultId,
                "patientId", patientId,
                "pacsImagingMode", "METADATA_ONLY_NO_PACS",
                "dicomRetrievalAllowed", false
        );
    }
}

package com.hospital.backend.service.quality;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class QualityComplaintBridgeService {

    public Map<String, String> buildPatientSafeView(
            String complaintId,
            String patientVisibleResponse,
            String internalConfidentialNotes) {
        return Map.of(
                "complaintId", complaintId,
                "patientVisibleResponse", patientVisibleResponse == null ? "" : patientVisibleResponse,
                "internalInvestigationExcluded", "true"
        );
    }
}

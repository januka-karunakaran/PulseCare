package com.hospital.backend.service.portal;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TeleconsultationEhrBridgeService {

    private final TelehealthClinicianService clinicianService;

    public Map<String, Object> buildAuthoritativeEncounterLink(
            String clinicianId,
            String appointmentId,
            String encounterId) {
        clinicianService.requireVerifiedClinician(clinicianId);
        return Map.of(
                "appointmentId", appointmentId,
                "encounterId", encounterId,
                "authoritativeEhrEndpoint", "/api/ehr/notes",
                "autoCompleted", false
        );
    }
}

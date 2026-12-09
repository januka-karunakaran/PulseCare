package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.TeleconsultationSession;
import com.hospital.backend.repository.portal.TeleconsultationSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelehealthJoinAuthorizationService {

    private final PatientPortalLinkingService linkingService;
    private final TelemedicineConsentService consentService;
    private final TeleconsultationSessionRepository sessionRepository;
    private final TelehealthMediaProviderAdapter mediaProviderAdapter;

    public String issueJoinGrant(
            String principalId,
            String patientId,
            String facilityId,
            String appointmentId,
            String role) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        consentService.requireActiveConsent(appointmentId);
        TeleconsultationSession session = sessionRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        if (!"READY".equals(session.getStatus()) && !"IN_PROGRESS".equals(session.getStatus())) {
            throw new IllegalStateException("Session is not READY or IN_PROGRESS");
        }
        return mediaProviderAdapter.createJoinGrant(appointmentId, principalId, role);
    }
}

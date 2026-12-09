package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.TeleconsultationSession;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelehealthWaitingRoomService {

    private final PatientPortalLinkingService linkingService;
    private final TeleconsultationSessionService sessionService;

    public Map<String, Object> checkIn(String principalId, String patientId, String facilityId, String appointmentId) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        TeleconsultationSession session = sessionService.transition(appointmentId, "WAITING");
        return Map.of(
                "appointmentId", session.getAppointmentId(),
                "status", session.getStatus(),
                "otherPatientsVisible", false,
                "notice", "Waiting for clinician admission. Not an emergency service."
        );
    }
}

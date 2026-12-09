package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.TeleconsultationSession;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelehealthDisruptionRecoveryService {

    private final TeleconsultationSessionService sessionService;

    public Map<String, Object> recordMediaFailure(String appointmentId, String failureReason) {
        TeleconsultationSession session = sessionService.transition(appointmentId, "FAILED");
        return Map.of(
                "appointmentId", session.getAppointmentId(),
                "status", session.getStatus(),
                "autoCompleted", false,
                "fallbackAction", "STAFF_RESCHEDULE_OR_IN_PERSON_ESCALATION",
                "reason", failureReason == null ? "MEDIA_DISRUPTION" : failureReason
        );
    }
}

package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.TeleconsultationSession;
import com.hospital.backend.repository.portal.TeleconsultationSessionRepository;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TeleconsultationSessionService {

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.of(
            "SCHEDULED", Set.of("WAITING", "CANCELLED", "NO_SHOW"),
            "WAITING", Set.of("READY", "CANCELLED", "NO_SHOW"),
            "READY", Set.of("IN_PROGRESS", "CANCELLED", "FAILED"),
            "IN_PROGRESS", Set.of("COMPLETED", "FAILED")
    );

    private final TeleconsultationSessionRepository sessionRepository;
    private final TelemedicineConsentService consentService;

    public TeleconsultationSession transition(String appointmentId, String nextStatus) {
        consentService.requireActiveConsent(appointmentId);
        TeleconsultationSession session = sessionRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        Set<String> allowed = ALLOWED_TRANSITIONS.getOrDefault(session.getStatus(), Set.of());
        if (!allowed.contains(nextStatus)) {
            throw new IllegalStateException(
                    "Invalid session transition from " + session.getStatus() + " to " + nextStatus);
        }
        session.setStatus(nextStatus);
        session.setUpdatedAt(Instant.now());
        return sessionRepository.save(session);
    }
}

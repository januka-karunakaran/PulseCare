package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.ReconciliationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.medsafety.MedicationReconciliationSession;
import com.hospital.backend.repository.medsafety.MedicationReconciliationSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class MedicationReconciliationSignOffService {

    private final MedicationReconciliationSessionRepository sessionRepository;

    public MedicationReconciliationSession signOff(String sessionId, String actorUserId, String notes) {
        MedicationReconciliationSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Reconciliation session not found: " + sessionId));
        if (session.getStatus() == ReconciliationStatus.SIGNED_OFF) {
            throw new BadRequestException("Reconciliation session is already signed off");
        }
        boolean hasUnresolved = session.getDiscrepancies().stream()
                .anyMatch(d -> !d.isResolved());
        if (hasUnresolved && (notes == null || notes.trim().length() < 10)) {
            throw new BadRequestException("Sign-off notes (min 10 chars) are required when unresolved discrepancies remain");
        }
        session.setStatus(ReconciliationStatus.SIGNED_OFF);
        session.setSignedOffByUserId(actorUserId);
        session.setSignedOffAt(Instant.now());
        session.setSignOffNotes(notes);
        return sessionRepository.save(session);
    }
}

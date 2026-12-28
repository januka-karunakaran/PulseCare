package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.ReconciliationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.medsafety.MedicationReconciliationSession;
import com.hospital.backend.repository.medsafety.MedicationReconciliationSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MedicationDiscrepancyService {

    private final MedicationReconciliationSessionRepository sessionRepository;

    public MedicationReconciliationSession resolveDiscrepancy(
            String sessionId,
            String discrepancyId,
            String decision) {
        if (decision == null || decision.isBlank()) {
            throw new BadRequestException("Discrepancy resolution decision is required");
        }
        MedicationReconciliationSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Reconciliation session not found: " + sessionId));
        if (session.getStatus() == ReconciliationStatus.SIGNED_OFF) {
            throw new BadRequestException("Cannot modify discrepancies on a signed-off reconciliation session");
        }

        MedicationReconciliationSession.DiscrepancyItem target = session.getDiscrepancies().stream()
                .filter(d -> discrepancyId.equals(d.getId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Discrepancy not found: " + discrepancyId));

        target.setResolved(true);
        target.setResolutionDecision(decision.trim());

        boolean allResolved = session.getDiscrepancies().stream().allMatch(MedicationReconciliationSession.DiscrepancyItem::isResolved);
        if (allResolved) {
            session.setStatus(ReconciliationStatus.PENDING_REVIEW);
        }
        return sessionRepository.save(session);
    }
}

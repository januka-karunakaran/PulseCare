package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedSafetyAlertStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.medsafety.MedicationSafetyAlert;
import com.hospital.backend.repository.medsafety.MedicationSafetyAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class MedSafetyAlertLifecycleService {

    private final MedicationSafetyAlertRepository alertRepository;

    public MedicationSafetyAlert resolve(String alertId, String actorUserId, String notes) {
        if (notes == null || notes.isBlank()) {
            throw new BadRequestException("Resolution notes are required");
        }
        MedicationSafetyAlert alert = requireNonTerminal(alertId);
        Instant now = Instant.now();
        alert.setResolvedByUserId(actorUserId);
        alert.setResolvedAt(now);
        alert.setResolutionNotes(notes.trim());
        appendTransition(alert, MedSafetyAlertStatus.RESOLVED, actorUserId, "Resolved: " + notes.trim(), now);
        return alertRepository.save(alert);
    }

    public MedicationSafetyAlert cancel(String alertId, String actorUserId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new BadRequestException("Cancellation reason is required");
        }
        MedicationSafetyAlert alert = requireNonTerminal(alertId);
        Instant now = Instant.now();
        appendTransition(alert, MedSafetyAlertStatus.CANCELLED, actorUserId, "Cancelled: " + reason.trim(), now);
        return alertRepository.save(alert);
    }

    protected MedicationSafetyAlert requireNonTerminal(String alertId) {
        MedicationSafetyAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Medication safety alert not found: " + alertId));
        if (alert.getStatus() == MedSafetyAlertStatus.RESOLVED || alert.getStatus() == MedSafetyAlertStatus.CANCELLED) {
            throw new BadRequestException("Cannot transition terminal medication safety alert");
        }
        return alert;
    }

    protected void appendTransition(
            MedicationSafetyAlert alert,
            MedSafetyAlertStatus target,
            String actorUserId,
            String reason,
            Instant now) {
        if (alert.getTransitions() == null) {
            alert.setTransitions(new ArrayList<>());
        }
        alert.getTransitions().add(MedicationSafetyAlert.AlertTransition.builder()
                .fromStatus(alert.getStatus())
                .toStatus(target)
                .actorUserId(actorUserId)
                .reason(reason)
                .occurredAt(now)
                .build());
        alert.setStatus(target);
        alert.setUpdatedAt(now);
    }
}

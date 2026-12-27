package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssAlertStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.repository.cdss.CdssAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CdssAlertAcknowledgementService {

    private final CdssAlertRepository alertRepository;

    public CdssAlert acknowledge(String alertId, String actorUserId, String notes) {
        CdssAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("CDSS alert not found: " + alertId));
        if (alert.getStatus() == CdssAlertStatus.RESOLVED || alert.getStatus() == CdssAlertStatus.CANCELLED) {
            throw new BadRequestException("Cannot acknowledge terminal CDSS alert");
        }
        Instant now = Instant.now();
        alert.setAcknowledgedByUserId(actorUserId);
        alert.setAcknowledgedAt(now);
        alert.setAcknowledgementNotes(notes);
        if (alert.getTransitions() == null) {
            alert.setTransitions(new ArrayList<>());
        }
        alert.getTransitions().add(CdssAlert.AlertTransition.builder()
                .fromStatus(alert.getStatus())
                .toStatus(CdssAlertStatus.ACKNOWLEDGED)
                .actorUserId(actorUserId)
                .reason(notes != null && !notes.isBlank() ? notes : "Clinician acknowledged alert")
                .occurredAt(now)
                .build());
        alert.setStatus(CdssAlertStatus.ACKNOWLEDGED);
        alert.setUpdatedAt(now);
        return alertRepository.save(alert);
    }
}

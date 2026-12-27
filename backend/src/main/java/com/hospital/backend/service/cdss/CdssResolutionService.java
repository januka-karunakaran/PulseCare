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
public class CdssResolutionService {

    private final CdssAlertRepository alertRepository;

    public CdssAlert resolve(String alertId, String reason, String actorUserId) {
        if (reason == null || reason.isBlank()) {
            throw new BadRequestException("Resolution reason is required");
        }
        CdssAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("CDSS alert not found: " + alertId));
        if (alert.getStatus() == CdssAlertStatus.RESOLVED || alert.getStatus() == CdssAlertStatus.CANCELLED) {
            throw new BadRequestException("CDSS alert is already in terminal state " + alert.getStatus());
        }

        Instant now = Instant.now();
        alert.setResolvedByUserId(actorUserId);
        alert.setResolvedAt(now);
        alert.setResolutionReason(reason.trim());
        if (alert.getTransitions() == null) {
            alert.setTransitions(new ArrayList<>());
        }
        alert.getTransitions().add(CdssAlert.AlertTransition.builder()
                .fromStatus(alert.getStatus())
                .toStatus(CdssAlertStatus.RESOLVED)
                .actorUserId(actorUserId)
                .reason("Resolved: " + reason.trim())
                .occurredAt(now)
                .build());
        alert.setStatus(CdssAlertStatus.RESOLVED);
        alert.setUpdatedAt(now);
        return alertRepository.save(alert);
    }
}

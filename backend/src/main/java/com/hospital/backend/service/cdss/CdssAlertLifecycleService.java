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
public class CdssAlertLifecycleService {

    private final CdssAlertRepository alertRepository;

    public CdssAlert transition(String alertId, CdssAlertStatus targetStatus, String actorUserId, String reason) {
        CdssAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("CDSS alert not found: " + alertId));
        if (alert.getStatus() == CdssAlertStatus.RESOLVED || alert.getStatus() == CdssAlertStatus.CANCELLED) {
            throw new BadRequestException("Cannot transition terminal CDSS alert in status " + alert.getStatus());
        }
        Instant now = Instant.now();
        if (alert.getTransitions() == null) {
            alert.setTransitions(new ArrayList<>());
        }
        alert.getTransitions().add(CdssAlert.AlertTransition.builder()
                .fromStatus(alert.getStatus())
                .toStatus(targetStatus)
                .actorUserId(actorUserId)
                .reason(reason)
                .occurredAt(now)
                .build());
        alert.setStatus(targetStatus);
        alert.setUpdatedAt(now);
        return alertRepository.save(alert);
    }

    public CdssAlert cancel(String alertId, String actorUserId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new BadRequestException("Cancellation reason is required");
        }
        return transition(alertId, CdssAlertStatus.CANCELLED, actorUserId, reason);
    }
}

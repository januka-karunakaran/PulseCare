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
public class CdssAlertAssignmentService {

    private final CdssAlertRepository alertRepository;

    public CdssAlert assign(String alertId, String targetUserId, String targetTeam, String actorUserId) {
        if ((targetUserId == null || targetUserId.isBlank()) && (targetTeam == null || targetTeam.isBlank())) {
            throw new BadRequestException("Either targetUserId or targetTeam is required for alert assignment");
        }
        CdssAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("CDSS alert not found: " + alertId));
        if (alert.getStatus() == CdssAlertStatus.RESOLVED || alert.getStatus() == CdssAlertStatus.CANCELLED) {
            throw new BadRequestException("Cannot assign terminal CDSS alert");
        }

        Instant now = Instant.now();
        alert.setAssignedToUserId(targetUserId);
        alert.setAssignedToTeam(targetTeam);
        alert.setAssignedAt(now);
        if (alert.getTransitions() == null) {
            alert.setTransitions(new ArrayList<>());
        }
        alert.getTransitions().add(CdssAlert.AlertTransition.builder()
                .fromStatus(alert.getStatus())
                .toStatus(CdssAlertStatus.ASSIGNED)
                .actorUserId(actorUserId)
                .reason("Assigned to " + (targetUserId != null ? targetUserId : targetTeam))
                .occurredAt(now)
                .build());
        alert.setStatus(CdssAlertStatus.ASSIGNED);
        alert.setUpdatedAt(now);
        return alertRepository.save(alert);
    }
}

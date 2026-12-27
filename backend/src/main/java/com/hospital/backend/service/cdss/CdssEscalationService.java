package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssAlertStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.model.cdss.CdssEscalationRecord;
import com.hospital.backend.repository.cdss.CdssAlertRepository;
import com.hospital.backend.repository.cdss.CdssEscalationRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CdssEscalationService {

    private static final String ESCALATION_ADVISORY =
            "Software escalation logged. Software escalation does not guarantee clinical response; follow local emergency protocols.";

    private final CdssAlertRepository alertRepository;
    private final CdssEscalationRecordRepository escalationRepository;

    public CdssEscalationRecord escalate(String alertId, String target, String actorUserId, String reason) {
        if (target == null || target.isBlank()) {
            throw new BadRequestException("Escalation target is required");
        }
        CdssAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("CDSS alert not found: " + alertId));
        if (alert.getStatus() == CdssAlertStatus.RESOLVED || alert.getStatus() == CdssAlertStatus.CANCELLED) {
            throw new BadRequestException("Cannot escalate terminal CDSS alert");
        }

        Instant now = Instant.now();
        int nextLevel = alert.getEscalationLevel() + 1;
        alert.setEscalationLevel(nextLevel);
        alert.setEscalatedToTarget(target);
        alert.setEscalatedAt(now);
        if (alert.getTransitions() == null) {
            alert.setTransitions(new ArrayList<>());
        }
        alert.getTransitions().add(CdssAlert.AlertTransition.builder()
                .fromStatus(alert.getStatus())
                .toStatus(CdssAlertStatus.ESCALATED)
                .actorUserId(actorUserId)
                .reason("Escalated (level " + nextLevel + ") to " + target + (reason != null ? ": " + reason : ""))
                .occurredAt(now)
                .build());
        alert.setStatus(CdssAlertStatus.ESCALATED);
        alert.setUpdatedAt(now);
        alertRepository.save(alert);

        return escalationRepository.save(CdssEscalationRecord.builder()
                .alertId(alertId)
                .patientId(alert.getPatientId())
                .escalationLevel(nextLevel)
                .escalatedToTarget(target)
                .escalatedByUserId(actorUserId)
                .reason(reason)
                .escalatedAt(now)
                .advisoryNotice(ESCALATION_ADVISORY)
                .build());
    }
}

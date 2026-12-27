package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssAlertStatus;
import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.model.cdss.CdssClinicalOverride;
import com.hospital.backend.repository.cdss.CdssAlertRepository;
import com.hospital.backend.repository.cdss.CdssClinicalOverrideRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CdssOverrideService {

    private final CdssAlertRepository alertRepository;
    private final CdssClinicalOverrideRepository overrideRepository;

    public CdssClinicalOverride overrideAlert(
            String alertId,
            CdssRiskLevel overriddenRiskLevel,
            String reason,
            String actorUserId) {
        if (reason == null || reason.trim().length() < 10) {
            throw new BadRequestException("A meaningful clinical override reason (at least 10 characters) is required");
        }
        CdssAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("CDSS alert not found: " + alertId));
        if (alert.getStatus() == CdssAlertStatus.RESOLVED || alert.getStatus() == CdssAlertStatus.CANCELLED) {
            throw new BadRequestException("Cannot override terminal CDSS alert");
        }

        Instant now = Instant.now();
        CdssRiskLevel originalSeverity = alert.getSeverity();
        alert.setOverriddenByUserId(actorUserId);
        alert.setOverriddenAt(now);
        alert.setOverrideReason(reason.trim());
        if (alert.getTransitions() == null) {
            alert.setTransitions(new ArrayList<>());
        }
        alert.getTransitions().add(CdssAlert.AlertTransition.builder()
                .fromStatus(alert.getStatus())
                .toStatus(CdssAlertStatus.OVERRIDDEN)
                .actorUserId(actorUserId)
                .reason("Clinical override: " + reason.trim())
                .occurredAt(now)
                .build());
        alert.setStatus(CdssAlertStatus.OVERRIDDEN);
        alert.setUpdatedAt(now);
        alertRepository.save(alert);

        return overrideRepository.save(CdssClinicalOverride.builder()
                .alertId(alertId)
                .riskAssessmentId(alert.getRiskAssessmentId())
                .patientId(alert.getPatientId())
                .originalRiskLevel(originalSeverity)
                .overriddenRiskLevel(overriddenRiskLevel != null ? overriddenRiskLevel : originalSeverity)
                .reason(reason.trim())
                .overriddenByUserId(actorUserId)
                .overriddenAt(now)
                .build());
    }
}

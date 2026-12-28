package com.hospital.backend.service.lis;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.lis.LisCriticalAlertStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.CriticalResultAlert;
import com.hospital.backend.repository.lis.CriticalResultAlertRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LisCriticalResolutionService {

    private static final Set<Role> ACK_ROLES = EnumSet.of(Role.ADMIN, Role.DOCTOR);

    private final CriticalResultAlertRepository alertRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public CriticalResultAlert acknowledgeAlert(String alertId, String notes) {
        User actor = authz.getCurrentUser();
        if (!ACK_ROLES.contains(actor.getRole())) {
            throw new AccessDeniedException("Only ADMIN or DOCTOR may acknowledge critical lab results");
        }
        CriticalResultAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Critical result alert not found: " + alertId));
        if (alert.getStatus() == LisCriticalAlertStatus.RESOLVED) {
            throw new BadRequestException("Alert is already RESOLVED");
        }
        Instant now = Instant.now();
        alert.setStatus(LisCriticalAlertStatus.ACKNOWLEDGED);
        alert.setAcknowledgedByUserId(actor.getId());
        alert.setAcknowledgedAt(now);
        alert.setAcknowledgementNotes(notes);
        alert.setUpdatedAt(now);
        CriticalResultAlert saved = alertRepository.save(alert);

        auditService.audit(saved.getPatientId(), "CriticalResultAlert", saved.getId(),
                ClinicalAuditAction.LIS_CRITICAL_ALERT_ACKNOWLEDGED, "SUCCESS", null, notes);
        return saved;
    }

    public CriticalResultAlert escalateAlert(String alertId, String escalateToUserId, String reason) {
        CriticalResultAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Critical result alert not found: " + alertId));
        if (alert.getStatus() == LisCriticalAlertStatus.ACKNOWLEDGED
                || alert.getStatus() == LisCriticalAlertStatus.RESOLVED) {
            throw new BadRequestException("Cannot escalate alert in status: " + alert.getStatus());
        }
        Instant now = Instant.now();
        alert.setEscalationLevel((alert.getEscalationLevel() != null ? alert.getEscalationLevel() : 0) + 1);
        alert.setEscalatedToUserId(escalateToUserId);
        alert.setEscalatedAt(now);
        alert.setStatus(LisCriticalAlertStatus.ESCALATED);
        alert.setUpdatedAt(now);
        CriticalResultAlert saved = alertRepository.save(alert);

        auditService.audit(saved.getPatientId(), "CriticalResultAlert", saved.getId(),
                ClinicalAuditAction.LIS_CRITICAL_ALERT_ESCALATED, "SUCCESS", null,
                "Escalated level " + saved.getEscalationLevel() + ": " + reason);
        return saved;
    }

    public CriticalResultAlert resolveAlert(String alertId) {
        CriticalResultAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Critical result alert not found: " + alertId));
        if (alert.getStatus() != LisCriticalAlertStatus.ACKNOWLEDGED) {
            throw new BadRequestException("Critical result alert must be ACKNOWLEDGED before RESOLVED");
        }
        alert.setStatus(LisCriticalAlertStatus.RESOLVED);
        alert.setUpdatedAt(Instant.now());
        return alertRepository.save(alert);
    }
}

package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.Role;
import com.hospital.backend.model.ClinicalAuditLog;
import com.hospital.backend.repository.ClinicalAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CdssAuditService {

    private final ClinicalAuditLogRepository auditLogRepository;

    public ClinicalAuditLog record(
            String actorUserId,
            Role actorRole,
            String patientId,
            String resourceType,
            String resourceId,
            ClinicalAuditAction action,
            String outcome,
            String nonPhiSummary) {
        ClinicalAuditLog entry = ClinicalAuditLog.builder()
                .actorUserId(actorUserId)
                .actorRole(actorRole)
                .patientId(patientId)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .action(action)
                .occurredAt(Instant.now())
                .correlationId(UUID.randomUUID().toString())
                .outcome(outcome)
                .details(nonPhiSummary)
                .build();
        return auditLogRepository.save(entry);
    }

    public List<ClinicalAuditLog> getPatientCdssAudit(String patientId) {
        return auditLogRepository.findByPatientIdOrderByOccurredAtDesc(patientId, PageRequest.of(0, 100)).getContent();
    }
}

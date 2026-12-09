package com.hospital.backend.service.quality;

import com.hospital.backend.model.quality.QualityAuditExecution;
import com.hospital.backend.repository.quality.QualityAuditExecutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QualityAuditExecutionService {

    private final QualityAuditExecutionRepository repository;

    public QualityAuditExecution publishAudit(String auditId, String approverId) {
        if (approverId == null || approverId.isBlank()) {
            throw new SecurityException("Authorized approver required for final audit publication");
        }
        QualityAuditExecution audit = repository.findById(auditId)
                .orElseThrow(() -> new IllegalArgumentException("Audit execution not found"));
        audit.setStatus("PUBLISHED");
        audit.setPublishedByStaffId(approverId);
        return repository.save(audit);
    }
}

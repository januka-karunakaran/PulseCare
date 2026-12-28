package com.hospital.backend.service.interop;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.model.interop.InteropAuditEvent;
import com.hospital.backend.repository.interop.InteropAuditEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InteropAuditService {

    private final InteropAuditEventRepository auditRepository;

    public InteropAuditEvent record(
            ClinicalAuditAction action,
            String resourceType,
            String resourceId,
            String correlationId,
            String outcome,
            String actorUserId,
            String summary
    ) {
        return auditRepository.save(InteropAuditEvent.builder()
                .action(action)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .correlationId(correlationId)
                .outcome(outcome)
                .actorUserId(actorUserId)
                .summary(summary)
                .occurredAt(Instant.now())
                .build());
    }

    public List<InteropAuditEvent> getRecentEvents() {
        return auditRepository.findTop100ByOrderByOccurredAtDesc();
    }
}

package com.hospital.backend.service.impl;

import com.hospital.backend.model.SurgicalExceptionEvent;
import com.hospital.backend.repository.SurgicalExceptionRepository;
import com.hospital.backend.service.SurgicalExceptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SurgicalExceptionServiceImpl implements SurgicalExceptionService {

    private final SurgicalExceptionRepository repository;

    @Override
    public SurgicalExceptionEvent recordException(String caseId, String exceptionType, String policyReference,
                                                  String reason, String idempotencyKey, String actorId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (policyReference == null || policyReference.isBlank()) {
            throw new IllegalStateException("Exception blocked: approved policyReference is required");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Exception reason is required");
        }
        SurgicalExceptionEvent ev = SurgicalExceptionEvent.builder()
                .caseId(caseId)
                .exceptionType(exceptionType)
                .policyReference(policyReference)
                .reason(reason)
                .idempotencyKey(idempotencyKey)
                .authorizedBy(actorId)
                .occurredAt(Instant.now())
                .build();
        return repository.save(ev);
    }
}

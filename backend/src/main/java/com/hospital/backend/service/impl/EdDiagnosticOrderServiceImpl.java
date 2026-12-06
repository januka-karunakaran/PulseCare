package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdDiagnosticOrder;
import com.hospital.backend.repository.EdDiagnosticOrderRepository;
import com.hospital.backend.service.EdDiagnosticOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdDiagnosticOrderServiceImpl implements EdDiagnosticOrderService {

    private final EdDiagnosticOrderRepository repository;

    @Override
    public EdDiagnosticOrder placeOrder(String visitId, String patientId, String orderType, String testCode, String idempotencyKey, String actorId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        return repository.save(EdDiagnosticOrder.builder()
                .visitId(visitId)
                .patientId(patientId)
                .orderType(orderType)
                .testCode(testCode)
                .idempotencyKey(idempotencyKey)
                .status("ORDERED")
                .orderedBy(actorId)
                .orderedAt(Instant.now())
                .build());
    }
}

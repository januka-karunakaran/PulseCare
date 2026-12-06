package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdDisposition;
import com.hospital.backend.repository.EdDispositionRepository;
import com.hospital.backend.service.EdDispositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdDispositionServiceImpl implements EdDispositionService {

    private final EdDispositionRepository repository;

    @Override
    @Transactional
    public EdDisposition approveDisposition(String visitId, String dispositionType, String targetRefId, String idempotencyKey, String clinicianId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        return repository.save(EdDisposition.builder()
                .visitId(visitId)
                .dispositionType(dispositionType)
                .targetRefId(targetRefId)
                .idempotencyKey(idempotencyKey)
                .approvedByClinicianId(clinicianId)
                .approvedAt(Instant.now())
                .build());
    }
}

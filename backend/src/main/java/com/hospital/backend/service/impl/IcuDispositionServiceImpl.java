package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuDisposition;
import com.hospital.backend.repository.IcuDispositionRepository;
import com.hospital.backend.service.IcuDispositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuDispositionServiceImpl implements IcuDispositionService {

    private final IcuDispositionRepository repository;

    @Override
    @Transactional
    public IcuDisposition approveTransferOrDischarge(String encounterId, String dispositionType, String destinationRefId, String idempotencyKey, String clinicianId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        return repository.save(IcuDisposition.builder()
                .encounterId(encounterId)
                .dispositionType(dispositionType)
                .destinationRefId(destinationRefId)
                .idempotencyKey(idempotencyKey)
                .approvedByClinicianId(clinicianId)
                .approvedAt(Instant.now())
                .build());
    }
}

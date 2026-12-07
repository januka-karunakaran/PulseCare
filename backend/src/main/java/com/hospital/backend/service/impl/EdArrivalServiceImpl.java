package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdArrivalRegistration;
import com.hospital.backend.repository.EdArrivalRegistrationRepository;
import com.hospital.backend.service.EdArrivalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdArrivalServiceImpl implements EdArrivalService {

    private final EdArrivalRegistrationRepository repository;

    @Override
    public EdArrivalRegistration registerArrival(String visitId, String arrivalMode, boolean unidentified, String idempotencyKey, String actorId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        EdArrivalRegistration reg = EdArrivalRegistration.builder()
                .visitId(visitId)
                .arrivalMode(arrivalMode)
                .identityVerificationStatus(unidentified ? "UNIDENTIFIED_UNKNOWN" : "VERIFIED")
                .idempotencyKey(idempotencyKey)
                .arrivedAt(Instant.now())
                .registeredAt(Instant.now())
                .registeredBy(actorId)
                .build();
        return repository.save(reg);
    }

    @Override
    public EdArrivalRegistration reconcileIdentity(String visitId, String actorId) {
        EdArrivalRegistration reg = repository.findByVisitId(visitId)
                .orElseThrow(() -> new IllegalArgumentException("Arrival registration not found for visit: " + visitId));
        reg.setIdentityVerificationStatus("RECONCILED");
        reg.setReconciledBy(actorId);
        reg.setReconciledAt(Instant.now());
        return repository.save(reg);
    }
}

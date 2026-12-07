package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuReferral;
import com.hospital.backend.repository.IcuReferralRepository;
import com.hospital.backend.service.IcuReferralService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuReferralServiceImpl implements IcuReferralService {

    private final IcuReferralRepository repository;

    @Override
    public IcuReferral createReferral(String patientId, String encounterId, String sourceUnit, String diagnosisRef, String idempotencyKey, String actorId) {
        if (encounterId == null || encounterId.isBlank()) {
            throw new IllegalArgumentException("Valid patient encounterId is required for ICU referral");
        }
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        return repository.save(IcuReferral.builder()
                .patientId(patientId)
                .encounterId(encounterId)
                .sourceUnit(sourceUnit)
                .diagnosisReference(diagnosisRef)
                .idempotencyKey(idempotencyKey)
                .status("REQUESTED")
                .requestedBy(actorId)
                .requestedAt(Instant.now())
                .build());
    }

    @Override
    public IcuReferral acceptReferral(String referralId, String clinicianId) {
        IcuReferral ref = repository.findById(referralId)
                .orElseThrow(() -> new IllegalArgumentException("ICU referral not found: " + referralId));
        if ("ACCEPTED".equals(ref.getStatus())) {
            return ref;
        }
        ref.setStatus("ACCEPTED");
        ref.setAcceptedBy(clinicianId);
        ref.setAcceptedAt(Instant.now());
        return repository.save(ref);
    }
}

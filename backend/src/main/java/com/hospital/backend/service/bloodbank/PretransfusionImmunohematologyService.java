package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.PretransfusionImmunohematology;
import com.hospital.backend.repository.bloodbank.PretransfusionImmunohematologyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PretransfusionImmunohematologyService {
    private final PretransfusionImmunohematologyRepository repository;

    public PretransfusionImmunohematology recordTest(PretransfusionImmunohematology test) {
        if (test.getSpecialistSignedBy() == null || test.getSpecialistSignedBy().isBlank()) {
            test.setStatus("UNVERIFIED");
        } else {
            test.setSignedAtUtc(Instant.now());
        }
        return repository.save(test);
    }

    public boolean isClearedForCrossmatch(String specimenId) {
        return repository.findBySpecimenId(specimenId)
            .map(t -> "VERIFIED_BY_AUTHORIZED_USER".equals(t.getStatus())
                && t.getSpecialistSignedBy() != null && !t.getSpecialistSignedBy().isBlank())
            .orElse(false);
    }
}

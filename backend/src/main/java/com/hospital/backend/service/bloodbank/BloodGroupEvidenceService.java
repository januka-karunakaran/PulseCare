package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodGroupEvidence;
import com.hospital.backend.repository.bloodbank.BloodGroupEvidenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BloodGroupEvidenceService {
    private final BloodGroupEvidenceRepository evidenceRepository;

    public BloodGroupEvidence recordEvidence(BloodGroupEvidence evidence) {
        if (evidence.getSignedBy() == null || evidence.getSignedBy().isBlank()) {
            evidence.setEvidenceStatus("UNVERIFIED");
        } else {
            evidence.setSignedAtUtc(Instant.now());
        }
        return evidenceRepository.save(evidence);
    }
}

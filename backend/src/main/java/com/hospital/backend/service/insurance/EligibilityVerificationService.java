package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.EligibilityVerificationEvidence;
import com.hospital.backend.repository.insurance.EligibilityVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EligibilityVerificationService {
    private final EligibilityVerificationRepository repository;

    public EligibilityVerificationEvidence recordEvidence(EligibilityVerificationEvidence ev) {
        if (ev.getVerifiedBy() == null || ev.getVerifiedBy().isBlank() ||
            ev.getEvidenceSource() == null || ev.getEvidenceSource().isBlank()) {
            ev.setStatus("UNKNOWN");
        } else {
            ev.setVerifiedAtUtc(Instant.now());
        }
        return repository.save(ev);
    }
}

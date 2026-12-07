package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodScreeningEvidence;
import com.hospital.backend.repository.bloodbank.BloodScreeningEvidenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BloodScreeningService {
    private final BloodScreeningEvidenceRepository screeningRepository;

    public BloodScreeningEvidence recordEvidence(BloodScreeningEvidence evidence) {
        if (evidence.getVerifiedBy() == null || evidence.getVerifiedBy().isBlank()) {
            evidence.setScreeningStatus("NOT_TESTED");
        } else {
            evidence.setVerifiedAtUtc(Instant.now());
        }
        return screeningRepository.save(evidence);
    }

    public boolean isReleaseEligible(String unitBarcode) {
        return screeningRepository.findByUnitBarcode(unitBarcode)
            .map(e -> "NEGATIVE_VERIFIED".equals(e.getScreeningStatus())
                && e.getVerifiedBy() != null && !e.getVerifiedBy().isBlank())
            .orElse(false);
    }
}

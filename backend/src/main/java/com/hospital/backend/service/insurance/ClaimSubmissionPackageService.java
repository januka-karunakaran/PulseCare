package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsuranceClaim;
import com.hospital.backend.repository.insurance.InsuranceClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimSubmissionPackageService {
    private final InsuranceClaimRepository claimRepository;

    public InsuranceClaim exportForManualSubmission(String claimNumber) {
        InsuranceClaim claim = claimRepository.findByClaimNumber(claimNumber)
            .orElseThrow(() -> new IllegalArgumentException("Claim not found: " + claimNumber));
        if (!"READY_FOR_SUBMISSION".equals(claim.getStatus())) {
            throw new IllegalStateException("Claim must be READY_FOR_SUBMISSION before export");
        }
        claim.setStatus("EXPORTED_FOR_MANUAL_SUBMISSION");
        return claimRepository.save(claim);
    }
}

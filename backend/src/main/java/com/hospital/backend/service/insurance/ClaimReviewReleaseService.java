package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsuranceClaim;
import com.hospital.backend.repository.insurance.InsuranceClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimReviewReleaseService {
    private final InsuranceClaimRepository claimRepository;

    public InsuranceClaim approveForRelease(String claimNumber, String preparerId, String reviewerId) {
        if (reviewerId == null || reviewerId.isBlank() || reviewerId.equals(preparerId)) {
            throw new SecurityException("Maker-checker violation: reviewer must be distinct from preparer");
        }
        InsuranceClaim claim = claimRepository.findByClaimNumber(claimNumber)
            .orElseThrow(() -> new IllegalArgumentException("Claim not found: " + claimNumber));
        claim.setStatus("READY_FOR_SUBMISSION");
        return claimRepository.save(claim);
    }
}

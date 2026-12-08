package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsuranceClaim;
import com.hospital.backend.repository.insurance.InsuranceClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayerAcknowledgmentService {
    private final InsuranceClaimRepository claimRepository;

    public InsuranceClaim recordAcknowledgment(String claimNumber, String payerAckRef) {
        if (payerAckRef == null || payerAckRef.isBlank()) {
            throw new IllegalArgumentException("Payer acknowledgment reference is required");
        }
        InsuranceClaim claim = claimRepository.findByClaimNumber(claimNumber)
            .orElseThrow(() -> new IllegalArgumentException("Claim not found: " + claimNumber));
        claim.setStatus("ACKNOWLEDGED_BY_PAYER");
        return claimRepository.save(claim);
    }
}

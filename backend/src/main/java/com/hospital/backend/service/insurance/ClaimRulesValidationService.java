package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsuranceClaim;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ClaimRulesValidationService {

    public void validateForReview(InsuranceClaim claim, int lineCount) {
        if (claim.getInvoiceId() == null || claim.getInvoiceId().isBlank()) {
            throw new IllegalStateException("Authoritative invoiceId is required");
        }
        if (claim.getClaimedAmount() == null || claim.getClaimedAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Claimed amount must be positive");
        }
        if (lineCount <= 0) {
            throw new IllegalStateException("At least one attested service line is required");
        }
    }
}

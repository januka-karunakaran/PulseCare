package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsuranceClaim;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ClaimRulesValidationServiceTest {
    private final ClaimRulesValidationService service = new ClaimRulesValidationService();

    @Test
    void blocksZeroAmountOrMissingLines() {
        InsuranceClaim c = new InsuranceClaim();
        c.setInvoiceId("INV-1");
        c.setClaimedAmount(BigDecimal.ZERO);
        assertThrows(IllegalStateException.class, () -> service.validateForReview(c, 1));
    }
}

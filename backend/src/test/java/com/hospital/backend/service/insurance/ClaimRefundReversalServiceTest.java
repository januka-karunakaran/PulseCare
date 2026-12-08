package com.hospital.backend.service.insurance;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClaimRefundReversalServiceTest {
    private final ClaimRefundReversalService service = new ClaimRefundReversalService();

    @Test
    void enforcesMakerCheckerAndOverpaymentBounds() {
        assertThrows(SecurityException.class,
            () -> service.approveRefund(new BigDecimal("100.00"), new BigDecimal("50.00"), "FIN-1", "FIN-1"));
        assertEquals(new BigDecimal("50.00"),
            service.approveRefund(new BigDecimal("100.00"), new BigDecimal("50.00"), "FIN-1", "FIN-2"));
    }
}

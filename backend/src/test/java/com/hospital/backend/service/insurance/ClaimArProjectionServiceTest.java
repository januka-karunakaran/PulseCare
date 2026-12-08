package com.hospital.backend.service.insurance;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ClaimArProjectionServiceTest {
    private final ClaimArProjectionService service = new ClaimArProjectionService();

    @Test
    void preventsShadowRevenueExceedingInvoice() {
        assertThrows(IllegalStateException.class,
            () -> service.projectReceivables(new BigDecimal("100.00"), new BigDecimal("80.00"), new BigDecimal("30.00")));
    }
}

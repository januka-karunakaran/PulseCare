package com.hospital.backend.service.insurance;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RemittanceAllocationServiceTest {
    private final RemittanceAllocationService service = new RemittanceAllocationService();

    @Test
    void blocksOverpaymentAndComputesExactBigDecimalBalance() {
        assertThrows(IllegalStateException.class,
            () -> service.allocate(new BigDecimal("100.00"), new BigDecimal("150.00")));
        assertEquals(new BigDecimal("25.00"),
            service.allocate(new BigDecimal("100.00"), new BigDecimal("75.00")));
    }
}

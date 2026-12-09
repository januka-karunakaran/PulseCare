package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.hr.HrLeavePayrollBridgeService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class HrLeavePayrollBridgeServiceTest {

    @Test
    void clipsUnpaidLeaveToPayrollPeriodBoundaries() {
        HrLeavePayrollBridgeService service = new HrLeavePayrollBridgeService();
        BigDecimal days = service.calculateUnpaidDaysInPeriod(
                LocalDate.of(2026, 11, 28),
                LocalDate.of(2026, 12, 3),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                false);
        assertEquals(new BigDecimal("3"), days);
    }
}

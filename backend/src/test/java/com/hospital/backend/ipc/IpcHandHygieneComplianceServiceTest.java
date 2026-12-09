package com.hospital.backend.ipc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.ipc.IpcHandHygieneComplianceService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class IpcHandHygieneComplianceServiceTest {

    @Test
    void returnsInsufficientDataWhenDenominatorIsZero() {
        IpcHandHygieneComplianceService service = new IpcHandHygieneComplianceService();
        assertEquals("INSUFFICIENT_DATA", service.calculateCompliance(0, 0).get("status"));
        assertEquals(new BigDecimal("80.00"), service.calculateCompliance(10, 8).get("compliancePercent"));
    }
}

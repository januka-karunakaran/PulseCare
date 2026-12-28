package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.AnalyzerProviderStatusDto;
import com.hospital.backend.enums.lis.LisAnalyzerProviderStatus;
import com.hospital.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UnconfiguredLabAnalyzerGatewayTest {

    private final UnconfiguredLabAnalyzerGateway gateway = new UnconfiguredLabAnalyzerGateway();

    @Test
    void getStatus_reportsNotConfigured() {
        AnalyzerProviderStatusDto status = gateway.getStatus();
        assertEquals(LisAnalyzerProviderStatus.NOT_CONFIGURED, status.getStatus());
        assertFalse(status.isConfigured());
    }

    @Test
    void dispatchOrder_failsClosedWhenNotConfigured() {
        assertThrows(BadRequestException.class, () -> gateway.dispatchOrder("INST-1", "ord-1"));
    }
}

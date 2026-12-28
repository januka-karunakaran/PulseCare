package com.hospital.backend.service.interop.hl7;

import com.hospital.backend.dto.interop.Hl7GatewayStatusDto;
import com.hospital.backend.enums.interop.Hl7ProviderStatus;
import com.hospital.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UnconfiguredHl7TransportGatewayTest {

    private final UnconfiguredHl7TransportGateway gateway = new UnconfiguredHl7TransportGateway();

    @Test
    void getStatus_reportsNotConfiguredAndSupportedProfiles() {
        Hl7GatewayStatusDto status = gateway.getStatus();
        assertEquals(Hl7ProviderStatus.NOT_CONFIGURED, status.getStatus());
        assertFalse(status.isConfigured());
        assertTrue(status.getSupportedMessageProfiles().contains("ORU^R01"));
    }

    @Test
    void transmitMessage_failsClosed() {
        assertThrows(BadRequestException.class, () -> gateway.transmitMessage("ep-1", "MSH|..."));
    }
}

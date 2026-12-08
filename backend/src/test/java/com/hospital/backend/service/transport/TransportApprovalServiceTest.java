package com.hospital.backend.service.transport;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransportApprovalServiceTest {
    private final TransportApprovalService service = new TransportApprovalService();

    @Test
    void failsClosedWithoutConsentOrException() {
        assertThrows(IllegalStateException.class,
            () -> service.validateApproval("DOC-1", "SOP-v1", null, null));
        assertDoesNotThrow(
            () -> service.validateApproval("DOC-1", "SOP-v1", "CONSENT-1", null));
    }
}

package com.hospital.backend.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.service.support.InternalPatientTransportService;
import org.junit.jupiter.api.Test;

class InternalPatientTransportServiceTest {

    @Test
    void requiresHandoverConfirmationToCompleteTransport() {
        InternalPatientTransportService service = new InternalPatientTransportService();
        assertThrows(IllegalStateException.class, () -> service.completeTransport("tr-1", ""));
        assertEquals("COMPLETED_HANDOVER_CONFIRMED", service.completeTransport("tr-1", "nurse-2").get("status"));
    }
}

package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.TeleconsultationSession;
import com.hospital.backend.service.portal.TeleconsultationSessionService;
import com.hospital.backend.service.portal.TelehealthDisruptionRecoveryService;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TelehealthDisruptionRecoveryServiceTest {

    @Test
    void marksSessionFailedWithoutAutoCompletion() {
        TeleconsultationSessionService sessionService = mock(TeleconsultationSessionService.class);
        when(sessionService.transition("apt-1", "FAILED")).thenReturn(
                TeleconsultationSession.builder().appointmentId("apt-1").status("FAILED").build());

        TelehealthDisruptionRecoveryService service = new TelehealthDisruptionRecoveryService(sessionService);
        Map<String, Object> res = service.recordMediaFailure("apt-1", "DROPPED_CALL");
        assertEquals("FAILED", res.get("status"));
        assertEquals(false, res.get("autoCompleted"));
    }
}

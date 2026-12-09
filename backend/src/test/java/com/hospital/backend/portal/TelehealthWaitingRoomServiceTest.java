package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.TeleconsultationSession;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.TeleconsultationSessionService;
import com.hospital.backend.service.portal.TelehealthWaitingRoomService;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TelehealthWaitingRoomServiceTest {

    @Test
    void checkInTransitionsToWaitingWithoutExposingOtherPatients() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        TeleconsultationSessionService sessionService = mock(TeleconsultationSessionService.class);
        when(sessionService.transition("apt-1", "WAITING")).thenReturn(
                TeleconsultationSession.builder().appointmentId("apt-1").status("WAITING").build());

        TelehealthWaitingRoomService service = new TelehealthWaitingRoomService(linkingService, sessionService);
        Map<String, Object> res = service.checkIn("user-1", "pat-1", "fac-1", "apt-1");
        assertEquals("WAITING", res.get("status"));
        assertEquals(false, res.get("otherPatientsVisible"));
    }
}

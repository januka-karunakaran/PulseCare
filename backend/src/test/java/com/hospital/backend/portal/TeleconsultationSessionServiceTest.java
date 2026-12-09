package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.TeleconsultationSession;
import com.hospital.backend.repository.portal.TeleconsultationSessionRepository;
import com.hospital.backend.service.portal.TeleconsultationSessionService;
import com.hospital.backend.service.portal.TelemedicineConsentService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TeleconsultationSessionServiceTest {

    @Test
    void enforcesStateMachineTransitions() {
        TeleconsultationSessionRepository repo = mock(TeleconsultationSessionRepository.class);
        TelemedicineConsentService consentService = mock(TelemedicineConsentService.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        TeleconsultationSessionService service = new TeleconsultationSessionService(repo, consentService);

        TeleconsultationSession session = TeleconsultationSession.builder()
                .appointmentId("apt-1")
                .status("SCHEDULED")
                .build();
        when(repo.findByAppointmentId("apt-1")).thenReturn(Optional.of(session));

        assertThrows(IllegalStateException.class, () -> service.transition("apt-1", "COMPLETED"));
        assertEquals("WAITING", service.transition("apt-1", "WAITING").getStatus());
    }
}

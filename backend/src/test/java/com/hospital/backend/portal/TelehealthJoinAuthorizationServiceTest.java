package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.TeleconsultationSession;
import com.hospital.backend.repository.portal.TeleconsultationSessionRepository;
import com.hospital.backend.service.portal.FailClosedTelehealthMediaAdapter;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.TelehealthJoinAuthorizationService;
import com.hospital.backend.service.portal.TelemedicineConsentService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TelehealthJoinAuthorizationServiceTest {

    @Test
    void failsClosedWhenSessionReadyButProviderNotConfigured() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        TelemedicineConsentService consentService = mock(TelemedicineConsentService.class);
        TeleconsultationSessionRepository sessionRepo = mock(TeleconsultationSessionRepository.class);
        when(sessionRepo.findByAppointmentId("apt-1")).thenReturn(Optional.of(
                TeleconsultationSession.builder().appointmentId("apt-1").status("READY").build()));

        TelehealthJoinAuthorizationService service = new TelehealthJoinAuthorizationService(
                linkingService, consentService, sessionRepo, new FailClosedTelehealthMediaAdapter());

        assertThrows(IllegalStateException.class,
                () -> service.issueJoinGrant("user-1", "pat-1", "fac-1", "apt-1", "PATIENT"));
    }
}

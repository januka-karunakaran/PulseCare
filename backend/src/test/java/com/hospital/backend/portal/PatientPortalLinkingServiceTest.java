package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PatientPortalAccountLink;
import com.hospital.backend.repository.portal.PatientPortalAccountLinkRepository;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PatientPortalLinkingServiceTest {

    @Test
    void blocksUnverifiedOrCrossPatientAccess() {
        PatientPortalAccountLinkRepository repo = mock(PatientPortalAccountLinkRepository.class);
        PatientPortalLinkingService service = new PatientPortalLinkingService(repo);

        PatientPortalAccountLink pending = PatientPortalAccountLink.builder()
                .id("lnk-1")
                .principalId("user-1")
                .patientId("pat-1")
                .facilityId("fac-1")
                .verificationStatus("PENDING_VERIFICATION")
                .build();

        when(repo.findByPrincipalIdAndFacilityId("user-1", "fac-1")).thenReturn(Optional.of(pending));
        assertThrows(SecurityException.class, () -> service.requireVerifiedAccess("user-1", "pat-1", "fac-1"));

        pending.setVerificationStatus("VERIFIED");
        assertThrows(SecurityException.class, () -> service.requireVerifiedAccess("user-1", "pat-2", "fac-1"));
        assertEquals("pat-1", service.requireVerifiedAccess("user-1", "pat-1", "fac-1").getPatientId());

        when(repo.findByPatientIdAndFacilityId("pat-1", "fac-1")).thenReturn(Optional.of(pending));
        assertThrows(SecurityException.class, () -> service.requestLink("user-2", "pat-1", "fac-1"));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }
}

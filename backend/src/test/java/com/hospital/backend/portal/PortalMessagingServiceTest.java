package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalMessageThread;
import com.hospital.backend.repository.portal.PortalMessageThreadRepository;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalMessagingService;
import org.junit.jupiter.api.Test;

class PortalMessagingServiceTest {

    @Test
    void createsThreadOnlyAfterVerifiedPatientAccess() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalMessageThreadRepository repo = mock(PortalMessageThreadRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PortalMessagingService service = new PortalMessagingService(linkingService, repo);

        PortalMessageThread thread = service.createThread("user-1", "pat-1", "fac-1", "OPD", "Appointment question");
        verify(linkingService).requireVerifiedAccess("user-1", "pat-1", "fac-1");
        assertEquals("OPEN", thread.getStatus());
    }
}

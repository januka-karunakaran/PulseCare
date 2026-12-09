package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalServiceRequest;
import com.hospital.backend.repository.portal.PortalServiceRequestRepository;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalServiceRequestService;
import org.junit.jupiter.api.Test;

class PortalServiceRequestServiceTest {

    @Test
    void createsAdministrativeRequestPendingHumanApproval() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalServiceRequestRepository repo = mock(PortalServiceRequestRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PortalServiceRequestService service = new PortalServiceRequestService(linkingService, repo);

        PortalServiceRequest req = service.submitRequest(
                "user-1", "pat-1", "fac-1", "MEDICAL_CERTIFICATE", "Fitness certificate");
        assertEquals("PENDING_HUMAN_APPROVAL", req.getStatus());
    }
}

package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalPrevisitIntake;
import com.hospital.backend.repository.portal.PortalPrevisitIntakeRepository;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalPrevisitIntakeService;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PortalPrevisitIntakeServiceTest {

    @Test
    void marksSubmittedIntakeAsPatientReportedUnverified() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalPrevisitIntakeRepository repo = mock(PortalPrevisitIntakeRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PortalPrevisitIntakeService service = new PortalPrevisitIntakeService(linkingService, repo);

        PortalPrevisitIntake saved = service.submitIntake(
                "user-1", "pat-1", "fac-1", "apt-1", "v1", Map.of("chiefComplaint", "Headache"));
        assertEquals("PATIENT_REPORTED_UNVERIFIED", saved.getProvenance());
        assertEquals("PENDING_STAFF_REVIEW", saved.getReviewStatus());
    }
}

package com.hospital.backend.phase14;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.ipc.IpcExposureInvestigation;
import com.hospital.backend.model.quality.SafetyIncidentReport;
import com.hospital.backend.repository.ipc.IpcExposureInvestigationRepository;
import com.hospital.backend.repository.quality.SafetyAdverseEventReviewRepository;
import com.hospital.backend.service.ipc.IpcExposureService;
import com.hospital.backend.service.quality.SafetyAdverseEventService;
import com.hospital.backend.service.quality.SafetyNearMissService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class Phase14SecurityAuthorizationTest {

    @Test
    void enforcesConfidentialityAcrossExposureNearMissAndAdverseEvents() {
        IpcExposureInvestigationRepository expRepo = mock(IpcExposureInvestigationRepository.class);
        when(expRepo.findById("exp-1")).thenReturn(Optional.of(
                IpcExposureInvestigation.builder().id("exp-1").facilityId("fac-1").build()));
        IpcExposureService expService = new IpcExposureService(expRepo);
        assertThrows(SecurityException.class, () -> expService.getRestricted("exp-1", "DOCTOR", "fac-1"));
        assertThrows(SecurityException.class, () -> expService.getRestricted("exp-1", "IPC_OFFICER", "fac-2"));

        SafetyNearMissService nearMissService = new SafetyNearMissService();
        SafetyIncidentReport report = SafetyIncidentReport.builder().id("inc-1").reporterStaffId("nurse-1").build();
        assertEquals("[REDACTED_REPORTER]", nearMissService.projectForViewer(report, "DOCTOR").get("reporterStaffId"));

        SafetyAdverseEventService aeService = new SafetyAdverseEventService(mock(SafetyAdverseEventReviewRepository.class));
        assertThrows(SecurityException.class, () -> aeService.getRestrictedReview("ae-1", "RECEPTIONIST"));
    }
}

package com.hospital.backend.ipc;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.ipc.IpcExposureInvestigation;
import com.hospital.backend.repository.ipc.IpcExposureInvestigationRepository;
import com.hospital.backend.service.ipc.IpcExposureService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IpcExposureServiceTest {

    @Test
    void blocksUnauthorizedRolesAndCrossFacilityAccess() {
        IpcExposureInvestigationRepository repo = mock(IpcExposureInvestigationRepository.class);
        when(repo.findById("exp-1")).thenReturn(Optional.of(
                IpcExposureInvestigation.builder().id("exp-1").facilityId("fac-1").build()));
        IpcExposureService service = new IpcExposureService(repo);

        assertThrows(SecurityException.class, () -> service.getRestricted("exp-1", "RECEPTIONIST", "fac-1"));
        assertThrows(SecurityException.class, () -> service.getRestricted("exp-1", "IPC_OFFICER", "fac-2"));
    }
}

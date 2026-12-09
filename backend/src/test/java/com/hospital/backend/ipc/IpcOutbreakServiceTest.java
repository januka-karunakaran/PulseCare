package com.hospital.backend.ipc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.ipc.IpcOutbreakInvestigation;
import com.hospital.backend.repository.ipc.IpcOutbreakInvestigationRepository;
import com.hospital.backend.service.ipc.IpcOutbreakService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IpcOutbreakServiceTest {

    @Test
    void requiresIpcLeadToConfirmOutbreak() {
        IpcOutbreakInvestigationRepository repo = mock(IpcOutbreakInvestigationRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        IpcOutbreakInvestigation ob = IpcOutbreakInvestigation.builder().id("ob-1").build();
        when(repo.findById("ob-1")).thenReturn(Optional.of(ob));

        IpcOutbreakService service = new IpcOutbreakService(repo);
        assertThrows(SecurityException.class, () -> service.confirmOutbreak("ob-1", ""));
        assertEquals("CONFIRMED", service.confirmOutbreak("ob-1", "ipc-lead-1").getStatus());
        assertEquals("NOT_CONFIGURED", ob.getPublicHealthReportingStatus());
    }
}

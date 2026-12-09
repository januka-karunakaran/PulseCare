package com.hospital.backend.ipc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.ipc.IpcIsolationPrecaution;
import com.hospital.backend.repository.ipc.IpcIsolationPrecautionRepository;
import com.hospital.backend.service.ipc.IpcIsolationService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IpcIsolationServiceTest {

    @Test
    void requiresClinicianAuthorizationToInitiateOrDiscontinue() {
        IpcIsolationPrecautionRepository repo = mock(IpcIsolationPrecautionRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        IpcIsolationService service = new IpcIsolationService(repo);

        IpcIsolationPrecaution noDoc = IpcIsolationPrecaution.builder().precautionType("AIRBORNE").build();
        assertThrows(SecurityException.class, () -> service.initiate(noDoc));

        noDoc.setId("iso-1");
        noDoc.setOrderingClinicianId("doc-1");
        assertEquals("ACTIVE", service.initiate(noDoc).getStatus());

        when(repo.findById("iso-1")).thenReturn(Optional.of(noDoc));
        assertThrows(SecurityException.class, () -> service.discontinue("iso-1", ""));
        assertEquals("DISCONTINUED", service.discontinue("iso-1", "doc-1").getStatus());
    }
}

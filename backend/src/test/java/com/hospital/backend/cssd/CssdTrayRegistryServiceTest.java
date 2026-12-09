package com.hospital.backend.cssd;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.cssd.CssdInstrumentTray;
import com.hospital.backend.repository.cssd.CssdInstrumentTrayRepository;
import com.hospital.backend.service.cssd.CssdTrayRegistryService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CssdTrayRegistryServiceTest {

    @Test
    void preventsDuplicateTrayCode() {
        CssdInstrumentTrayRepository repo = mock(CssdInstrumentTrayRepository.class);
        CssdInstrumentTray tray = CssdInstrumentTray.builder().trayCode("TRAY-001").build();
        when(repo.findByTrayCode("TRAY-001")).thenReturn(Optional.of(tray));

        CssdTrayRegistryService service = new CssdTrayRegistryService(repo);
        assertThrows(IllegalStateException.class, () -> service.registerTray(tray));
    }
}

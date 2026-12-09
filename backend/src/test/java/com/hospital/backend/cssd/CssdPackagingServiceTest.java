package com.hospital.backend.cssd;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.repository.cssd.CssdInstrumentTrayRepository;
import com.hospital.backend.service.cssd.CssdPackagingService;
import org.junit.jupiter.api.Test;

class CssdPackagingServiceTest {

    @Test
    void blocksPackagingWhenDamagedOrIncomplete() {
        CssdPackagingService service = new CssdPackagingService(mock(CssdInstrumentTrayRepository.class));
        assertThrows(IllegalStateException.class, () -> service.packageTray("t-1", false, false));
        assertThrows(IllegalStateException.class, () -> service.packageTray("t-1", true, true));
    }
}

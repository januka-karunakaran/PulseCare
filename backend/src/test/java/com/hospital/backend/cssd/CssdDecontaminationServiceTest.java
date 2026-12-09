package com.hospital.backend.cssd;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.model.cssd.CssdInstrumentTray;
import com.hospital.backend.repository.cssd.CssdInstrumentTrayRepository;
import com.hospital.backend.service.cssd.CssdDecontaminationService;
import org.junit.jupiter.api.Test;

class CssdDecontaminationServiceTest {

    @Test
    void blocksSterilizationBeforeDecontamination() {
        CssdDecontaminationService service = new CssdDecontaminationService(mock(CssdInstrumentTrayRepository.class));
        CssdInstrumentTray dirty = CssdInstrumentTray.builder().processingStatus("DIRTY_COLLECTED").build();
        assertThrows(IllegalStateException.class, () -> service.requireDecontaminatedBeforeSterilization(dirty));
    }
}

package com.hospital.backend.cssd;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.cssd.CssdInstrumentTray;
import com.hospital.backend.repository.cssd.CssdInstrumentTrayRepository;
import com.hospital.backend.service.cssd.CssdDistributionRecallService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CssdDistributionRecallServiceTest {

    @Test
    void blocksIssuingRecalledOrQuarantinedTray() {
        CssdInstrumentTrayRepository repo = mock(CssdInstrumentTrayRepository.class);
        when(repo.findById("t-1")).thenReturn(Optional.of(
                CssdInstrumentTray.builder().id("t-1").processingStatus("RECALLED").build()));
        CssdDistributionRecallService service = new CssdDistributionRecallService(repo);
        assertThrows(IllegalStateException.class, () -> service.issueTray("t-1", "OR-1"));
    }
}

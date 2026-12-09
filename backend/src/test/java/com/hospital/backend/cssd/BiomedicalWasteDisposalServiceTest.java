package com.hospital.backend.cssd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.cssd.BiomedicalWasteBatch;
import com.hospital.backend.repository.cssd.BiomedicalWasteBatchRepository;
import com.hospital.backend.service.cssd.BiomedicalWasteDisposalService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BiomedicalWasteDisposalServiceTest {

    @Test
    void blocksDisposalWithoutEvidenceAndReportsNotConfiguredProvider() {
        BiomedicalWasteBatchRepository repo = mock(BiomedicalWasteBatchRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repo.findById("wb-1")).thenReturn(Optional.of(BiomedicalWasteBatch.builder().id("wb-1").build()));

        BiomedicalWasteDisposalService service = new BiomedicalWasteDisposalService(repo);
        assertEquals("NOT_CONFIGURED", service.getExternalDisposalProviderStatus());
        assertThrows(IllegalStateException.class, () -> service.confirmDisposal("wb-1", "", "rev-1"));
        assertEquals("DISPOSED_VERIFIED", service.confirmDisposal("wb-1", "MAN-001", "rev-1").getStatus());
    }
}

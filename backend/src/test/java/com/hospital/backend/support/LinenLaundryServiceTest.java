package com.hospital.backend.support;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.support.LinenBatch;
import com.hospital.backend.repository.support.LinenBatchRepository;
import com.hospital.backend.service.support.LinenLaundryService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LinenLaundryServiceTest {

    @Test
    void blocksDistributingContaminatedLinen() {
        LinenBatchRepository repo = mock(LinenBatchRepository.class);
        when(repo.findById("lb-1")).thenReturn(Optional.of(
                LinenBatch.builder().id("lb-1").contaminated(true).status("COLLECTED").build()));
        LinenLaundryService service = new LinenLaundryService(repo);
        assertThrows(IllegalStateException.class, () -> service.distributeCleanLinen("lb-1"));
    }
}

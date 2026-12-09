package com.hospital.backend.cssd;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.model.cssd.BiomedicalWasteBatch;
import com.hospital.backend.repository.cssd.BiomedicalWasteBatchRepository;
import com.hospital.backend.service.cssd.BiomedicalWasteService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class BiomedicalWasteServiceTest {

    @Test
    void rejectsNonPositiveQuantity() {
        BiomedicalWasteService service = new BiomedicalWasteService(mock(BiomedicalWasteBatchRepository.class));
        BiomedicalWasteBatch invalid = BiomedicalWasteBatch.builder()
                .quantity(new BigDecimal("-1.5"))
                .unit("KG")
                .build();
        assertThrows(IllegalArgumentException.class, () -> service.collectWaste(invalid));
    }
}

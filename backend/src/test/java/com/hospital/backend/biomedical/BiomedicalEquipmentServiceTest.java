package com.hospital.backend.biomedical;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.biomedical.BiomedicalEquipment;
import com.hospital.backend.repository.biomedical.BiomedicalEquipmentRepository;
import com.hospital.backend.service.biomedical.BiomedicalEquipmentService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BiomedicalEquipmentServiceTest {

    @Test
    void preventsDuplicateAssetTag() {
        BiomedicalEquipmentRepository repo = mock(BiomedicalEquipmentRepository.class);
        BiomedicalEquipment eq = BiomedicalEquipment.builder().assetTag("BIO-001").build();
        when(repo.findByAssetTag("BIO-001")).thenReturn(Optional.of(eq));

        BiomedicalEquipmentService service = new BiomedicalEquipmentService(repo);
        assertThrows(IllegalStateException.class, () -> service.register(eq));
    }
}

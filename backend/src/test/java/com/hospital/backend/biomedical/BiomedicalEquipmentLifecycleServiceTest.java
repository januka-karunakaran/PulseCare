package com.hospital.backend.biomedical;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.biomedical.BiomedicalEquipment;
import com.hospital.backend.repository.biomedical.BiomedicalEquipmentRepository;
import com.hospital.backend.service.biomedical.BiomedicalEquipmentLifecycleService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BiomedicalEquipmentLifecycleServiceTest {

    @Test
    void blocksAssigningQuarantinedOrOutOfServiceEquipment() {
        BiomedicalEquipmentRepository repo = mock(BiomedicalEquipmentRepository.class);
        when(repo.findById("eq-1")).thenReturn(Optional.of(
                BiomedicalEquipment.builder().id("eq-1").lifecycleStatus("QUARANTINED").build()));
        BiomedicalEquipmentLifecycleService service = new BiomedicalEquipmentLifecycleService(repo);
        assertThrows(IllegalStateException.class, () -> service.assignEquipment("eq-1"));
    }
}

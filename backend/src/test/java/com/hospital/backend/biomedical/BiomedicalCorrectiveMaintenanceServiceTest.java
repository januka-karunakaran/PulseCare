package com.hospital.backend.biomedical;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.biomedical.BiomedicalEquipment;
import com.hospital.backend.repository.biomedical.BiomedicalEquipmentRepository;
import com.hospital.backend.service.biomedical.BiomedicalCorrectiveMaintenanceService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BiomedicalCorrectiveMaintenanceServiceTest {

    @Test
    void requiresSafetyVerificationBeforeReturnToService() {
        BiomedicalEquipmentRepository repo = mock(BiomedicalEquipmentRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repo.findById("eq-1")).thenReturn(Optional.of(
                BiomedicalEquipment.builder().id("eq-1").lifecycleStatus("UNDER_MAINTENANCE").build()));

        BiomedicalCorrectiveMaintenanceService service = new BiomedicalCorrectiveMaintenanceService(repo);
        assertThrows(IllegalStateException.class, () -> service.returnToService("eq-1", false, "eng-1"));
        assertEquals("AVAILABLE", service.returnToService("eq-1", true, "eng-1").getLifecycleStatus());
    }
}

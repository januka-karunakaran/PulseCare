package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodSupplierIntake;
import com.hospital.backend.repository.bloodbank.BloodSupplierIntakeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodSupplierIntakeServiceTest {
    @Mock
    private BloodSupplierIntakeRepository intakeRepository;

    @InjectMocks
    private BloodSupplierIntakeService service;

    @Test
    void preventsDuplicateExternalUnitAcceptance() {
        BloodSupplierIntake existing = new BloodSupplierIntake();
        existing.setExternalUnitId("NBTS-001");
        when(intakeRepository.findByExternalUnitId("NBTS-001")).thenReturn(Optional.of(existing));

        BloodSupplierIntake incoming = new BloodSupplierIntake();
        incoming.setExternalUnitId("NBTS-001");
        assertThrows(IllegalStateException.class, () -> service.recordIntake(incoming));
    }
}

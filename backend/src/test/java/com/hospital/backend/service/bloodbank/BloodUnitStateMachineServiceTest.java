package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodUnitStateMachineServiceTest {
    @Mock
    private BloodUnitRepository unitRepository;
    @Mock
    private BloodScreeningService screeningService;

    @InjectMocks
    private BloodUnitStateMachineService service;

    @Test
    void blocksTerminalMutationAndUnscreenedRelease() {
        BloodUnit discarded = new BloodUnit();
        discarded.setUnitBarcode("U-DISC");
        discarded.setStatus("DISCARDED");
        when(unitRepository.findByUnitBarcode("U-DISC")).thenReturn(Optional.of(discarded));
        assertThrows(IllegalStateException.class, () -> service.transition("U-DISC", "AVAILABLE"));

        BloodUnit quarantined = new BloodUnit();
        quarantined.setUnitBarcode("U-QUAR");
        quarantined.setStatus("QUARANTINED");
        when(unitRepository.findByUnitBarcode("U-QUAR")).thenReturn(Optional.of(quarantined));
        when(screeningService.isReleaseEligible("U-QUAR")).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> service.transition("U-QUAR", "AVAILABLE"));
    }
}

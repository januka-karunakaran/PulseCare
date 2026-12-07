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
class BloodRecallDisposalServiceTest {
    @Mock
    private BloodUnitRepository unitRepository;

    @InjectMocks
    private BloodRecallDisposalService service;

    @Test
    void blocksRecalledUnitReturnToStock() {
        BloodUnit recalled = new BloodUnit();
        recalled.setUnitBarcode("U-REC");
        recalled.setStatus("RECALLED");
        when(unitRepository.findByUnitBarcode("U-REC")).thenReturn(Optional.of(recalled));

        assertThrows(IllegalStateException.class, () -> service.returnToStock("U-REC", "TECH-1"));
    }
}

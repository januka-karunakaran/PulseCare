package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodUnitRegistryServiceTest {
    @Mock
    private BloodUnitRepository unitRepository;

    @InjectMocks
    private BloodUnitRegistryService service;

    @Test
    void rejectsDuplicateBarcodeAndClearsPatientAttachment() {
        BloodUnit existing = new BloodUnit();
        existing.setUnitBarcode("UNIT-1");
        when(unitRepository.findByUnitBarcode("UNIT-1")).thenReturn(Optional.of(existing));

        BloodUnit dup = new BloodUnit();
        dup.setUnitBarcode("UNIT-1");
        assertThrows(IllegalStateException.class, () -> service.registerUnit(dup));

        BloodUnit fresh = new BloodUnit();
        fresh.setUnitBarcode("UNIT-2");
        fresh.setAttachedPatientId("PAT-999");
        when(unitRepository.findByUnitBarcode("UNIT-2")).thenReturn(Optional.empty());
        when(unitRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        BloodUnit saved = service.registerUnit(fresh);
        assertNull(saved.getAttachedPatientId());
    }
}

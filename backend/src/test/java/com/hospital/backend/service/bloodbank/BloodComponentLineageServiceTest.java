package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodComponentLineage;
import com.hospital.backend.repository.bloodbank.BloodComponentLineageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodComponentLineageServiceTest {
    @Mock
    private BloodComponentLineageRepository lineageRepository;

    @InjectMocks
    private BloodComponentLineageService service;

    @Test
    void preventsDuplicateOffspringUnitId() {
        BloodComponentLineage existing = new BloodComponentLineage();
        existing.setChildUnitBarcode("CHILD-1");
        when(lineageRepository.findByChildUnitBarcode("CHILD-1")).thenReturn(Optional.of(existing));

        BloodComponentLineage dup = new BloodComponentLineage();
        dup.setChildUnitBarcode("CHILD-1");
        assertThrows(IllegalStateException.class, () -> service.recordDivision(dup));
    }
}

package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import com.hospital.backend.repository.bloodbank.CrossmatchAttestationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodIssueReleaseServiceTest {
    @Mock
    private BloodUnitRepository unitRepository;
    @Mock
    private CrossmatchAttestationRepository crossmatchRepository;

    @InjectMocks
    private BloodIssueReleaseService service;

    @Test
    void blocksWrongPatientIssue() {
        BloodUnit unit = new BloodUnit();
        unit.setUnitBarcode("U-1");
        unit.setStatus("RESERVED");
        unit.setAttachedPatientId("PAT-1");
        when(unitRepository.findByUnitBarcode("U-1")).thenReturn(Optional.of(unit));

        assertThrows(IllegalStateException.class,
            () -> service.issueUnit("U-1", "PAT-2", "TECH-1", "DOC-1"));
    }
}

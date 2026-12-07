package com.hospital.backend.service.bloodbank;

import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class EmergencyReleaseExceptionServiceTest {
    @Mock
    private BloodUnitRepository unitRepository;

    @InjectMocks
    private EmergencyReleaseExceptionService service;

    @Test
    void failsClosedWithoutPolicyOrDualSignatures() {
        assertThrows(IllegalStateException.class,
            () -> service.releaseWithException("U-1", "PAT-1", false, "DOC-1", "TO-1", "Massive hemorrhage"));
        assertThrows(IllegalStateException.class,
            () -> service.releaseWithException("U-1", "PAT-1", true, "DOC-1", "", "Massive hemorrhage"));
    }
}

package com.hospital.backend.service.bloodbank;

import com.hospital.backend.repository.bloodbank.BloodUnitReservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodUnitReservationServiceTest {
    @Mock
    private BloodUnitReservationRepository reservationRepository;
    @Mock
    private BloodUnitAtomicService atomicService;

    @InjectMocks
    private BloodUnitReservationService service;

    @Test
    void blocksReservationWhenAtomicReserveFails() {
        when(atomicService.reserveAtomically("U-QUAR", "PAT-1"))
            .thenThrow(new IllegalStateException("Unit not available"));
        assertThrows(IllegalStateException.class, () -> service.reserve("U-QUAR", "REQ-1", "PAT-1", "TECH-1"));
    }
}

package com.hospital.backend.service;

import com.hospital.backend.repository.PacuRecoveryRepository;
import com.hospital.backend.service.impl.PacuRecoveryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PacuRecoveryServiceTest {

    @Mock
    private PacuRecoveryRepository repository;

    @InjectMocks
    private PacuRecoveryServiceImpl service;

    @Test
    void admitToPacu_blocksDoubleOccupancy() {
        when(repository.existsByPacuBedIdAndActiveInPacuTrue("PACU-1")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.admitToPacu("c1", "p1", "PACU-1", false));
    }
}

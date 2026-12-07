package com.hospital.backend.service;

import com.hospital.backend.repository.IcuEquipmentAssignmentRepository;
import com.hospital.backend.service.impl.IcuEquipmentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuEquipmentServiceTest {

    @Mock
    private IcuEquipmentAssignmentRepository repository;

    @InjectMocks
    private IcuEquipmentServiceImpl service;

    @Test
    void assignEquipment_blocksDoubleAssignment() {
        when(repository.existsByEquipmentIdAndActiveTrue("VENT-1")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.assignEquipment("VENT-1", "e1", "rt1"));
    }
}

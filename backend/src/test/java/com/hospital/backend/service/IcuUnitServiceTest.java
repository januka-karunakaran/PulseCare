package com.hospital.backend.service;

import com.hospital.backend.repository.IcuUnitRepository;
import com.hospital.backend.service.impl.IcuUnitServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuUnitServiceTest {

    @Mock
    private IcuUnitRepository repository;

    @InjectMocks
    private IcuUnitServiceImpl service;

    @Test
    void createUnit_rejectsDuplicateUnitCode() {
        when(repository.existsBySiteIdAndUnitCode("MAIN", "ICU-1")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.createUnit("MAIN", "ICU-1", "Medical ICU", 12, true));
    }
}

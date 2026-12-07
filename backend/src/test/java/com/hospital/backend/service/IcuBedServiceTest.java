package com.hospital.backend.service;

import com.hospital.backend.repository.IcuBedRepository;
import com.hospital.backend.service.impl.IcuBedServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuBedServiceTest {

    @Mock
    private IcuBedRepository repository;

    @InjectMocks
    private IcuBedServiceImpl service;

    @Test
    void registerBed_rejectsDuplicateBed() {
        when(repository.existsBySiteIdAndUnitCodeAndBedCode("MAIN", "ICU-1", "BED-01")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.registerBed("MAIN", "ICU-1", "BED-01", true, false));
    }
}

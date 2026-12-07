package com.hospital.backend.service;

import com.hospital.backend.repository.RadiologyModalityRepository;
import com.hospital.backend.service.impl.RadiologyModalityServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RadiologyModalityServiceTest {

    @Mock
    private RadiologyModalityRepository repository;

    @InjectMocks
    private RadiologyModalityServiceImpl service;

    @Test
    void registerModality_rejectsDuplicateRoomInSite() {
        when(repository.existsBySiteIdAndRoomCode("MAIN", "CT-1")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.registerModality("MAIN", "CT-1", "CT"));
    }
}

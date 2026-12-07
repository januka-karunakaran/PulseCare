package com.hospital.backend.service;

import com.hospital.backend.repository.ImagingPrepScreeningRepository;
import com.hospital.backend.service.impl.ImagingPrepScreeningServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ImagingPrepScreeningServiceTest {

    @Mock
    private ImagingPrepScreeningRepository repository;

    @InjectMocks
    private ImagingPrepScreeningServiceImpl service;

    @Test
    void recordScreening_requiresConsentDocRef() {
        assertThrows(IllegalArgumentException.class,
                () -> service.recordScreening("o1", true, true, true, "", "nurse1"));
    }
}

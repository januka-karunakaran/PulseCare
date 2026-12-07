package com.hospital.backend.service;

import com.hospital.backend.repository.ImagingContrastEventRepository;
import com.hospital.backend.service.impl.ImagingContrastServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ImagingContrastServiceTest {

    @Mock
    private ImagingContrastEventRepository repository;

    @InjectMocks
    private ImagingContrastServiceImpl service;

    @Test
    void recordContrast_blocksWithoutAllergyAndConsentVerification() {
        assertThrows(IllegalStateException.class,
                () -> service.recordContrast("o1", "Iohexol", "80", false, "tech1"));
    }
}

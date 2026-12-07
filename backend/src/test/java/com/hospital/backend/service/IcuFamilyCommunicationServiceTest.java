package com.hospital.backend.service;

import com.hospital.backend.repository.IcuFamilyCommunicationRepository;
import com.hospital.backend.service.impl.IcuFamilyCommunicationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IcuFamilyCommunicationServiceTest {

    @Mock
    private IcuFamilyCommunicationRepository repository;

    @InjectMocks
    private IcuFamilyCommunicationServiceImpl service;

    @Test
    void recordUpdate_blocksWithoutConsent() {
        assertThrows(IllegalStateException.class,
                () -> service.recordUpdate("e1", false, "SPOUSE", "Stable", "doc1"));
    }
}

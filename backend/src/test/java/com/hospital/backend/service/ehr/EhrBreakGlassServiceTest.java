package com.hospital.backend.service.ehr;

import com.hospital.backend.repository.ehr.EhrBreakGlassRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class EhrBreakGlassServiceTest {
    @Mock
    private EhrBreakGlassRepository repository;

    @InjectMocks
    private EhrBreakGlassService service;

    @Test
    void blocksBreakGlassWithoutReason() {
        assertThrows(SecurityException.class, () -> service.requestEmergencyAccess("PAT-1", "DOC-1", ""));
    }
}

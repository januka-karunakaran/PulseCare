package com.hospital.backend.service;

import com.hospital.backend.repository.SurgicalExceptionRepository;
import com.hospital.backend.service.impl.SurgicalExceptionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SurgicalExceptionServiceTest {

    @Mock
    private SurgicalExceptionRepository repository;

    @InjectMocks
    private SurgicalExceptionServiceImpl service;

    @Test
    void recordException_blocksMissingPolicyReference() {
        assertThrows(IllegalStateException.class, () ->
                service.recordException("c1", "EMERGENCY_OVERRIDE", "", "Life-saving", "k1", "doc1"));
    }
}

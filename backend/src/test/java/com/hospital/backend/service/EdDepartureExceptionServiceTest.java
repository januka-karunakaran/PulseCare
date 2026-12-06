package com.hospital.backend.service;

import com.hospital.backend.repository.EdDepartureExceptionRepository;
import com.hospital.backend.service.impl.EdDepartureExceptionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EdDepartureExceptionServiceTest {

    @Mock
    private EdDepartureExceptionRepository repository;

    @InjectMocks
    private EdDepartureExceptionServiceImpl service;

    @Test
    void recordException_requiresReason() {
        assertThrows(IllegalArgumentException.class, () -> service.recordException("v1", "LWBS", "", "nurse1"));
    }
}

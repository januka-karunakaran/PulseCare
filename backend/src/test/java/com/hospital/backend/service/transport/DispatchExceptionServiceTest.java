package com.hospital.backend.service.transport;

import com.hospital.backend.repository.transport.AmbulanceDispatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class DispatchExceptionServiceTest {
    @Mock
    private AmbulanceDispatchRepository dispatchRepository;

    @InjectMocks
    private DispatchExceptionService service;

    @Test
    void requiresReasonAndApprovalForDiversion() {
        assertThrows(IllegalArgumentException.class,
            () -> service.recordException("DISP-1", "DIVERTED", "", "DISP-SUP"));
    }
}

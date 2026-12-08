package com.hospital.backend.service.transport;

import com.hospital.backend.repository.transport.TransportRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class TransportRequestServiceTest {
    @Mock
    private TransportRequestRepository requestRepository;

    @InjectMocks
    private TransportRequestService service;

    @Test
    void enforcesPatientIdorGuard() {
        assertThrows(SecurityException.class, () -> service.getForPatient("PAT-1", "PAT-2", false));
    }
}

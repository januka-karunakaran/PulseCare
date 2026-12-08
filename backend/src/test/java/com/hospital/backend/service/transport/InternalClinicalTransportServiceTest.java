package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportRequest;
import com.hospital.backend.repository.transport.TransportRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class InternalClinicalTransportServiceTest {
    @Mock
    private TransportRequestRepository requestRepository;

    @InjectMocks
    private InternalClinicalTransportService service;

    @Test
    void blocksUnauthorizedInternalHandoff() {
        assertThrows(IllegalStateException.class,
            () -> service.requestInternalHandoff(new TransportRequest(), "ICU", ""));
    }
}

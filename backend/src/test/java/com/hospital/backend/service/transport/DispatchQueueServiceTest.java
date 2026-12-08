package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportRequest;
import com.hospital.backend.repository.transport.TransportRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DispatchQueueServiceTest {
    @Mock
    private TransportRequestRepository requestRepository;

    @InjectMocks
    private DispatchQueueService service;

    @Test
    void filtersSubmittedRequestsForManualTriage() {
        TransportRequest r1 = new TransportRequest();
        r1.setStatus("SUBMITTED");
        TransportRequest r2 = new TransportRequest();
        r2.setStatus("COMPLETED");
        when(requestRepository.findAll()).thenReturn(List.of(r1, r2));

        assertEquals(1, service.getPendingQueue().size());
    }
}

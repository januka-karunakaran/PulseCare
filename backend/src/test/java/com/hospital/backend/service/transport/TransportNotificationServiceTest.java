package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportNotificationEvent;
import com.hospital.backend.repository.transport.TransportNotificationEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportNotificationServiceTest {
    @Mock
    private TransportNotificationEventRepository repository;

    @InjectMocks
    private TransportNotificationService service;

    @Test
    void redactsPhiInTransportOutbox() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        TransportNotificationEvent ev = service.enqueue("DISPATCH_ALERT", "Call patient@example.com or 555-123-4567");
        assertFalse(ev.getRedactedMessage().contains("patient@example.com"));
        assertFalse(ev.getRedactedMessage().contains("555-123-4567"));
    }
}

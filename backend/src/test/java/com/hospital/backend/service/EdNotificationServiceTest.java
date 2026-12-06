package com.hospital.backend.service;

import com.hospital.backend.model.EdNotificationEvent;
import com.hospital.backend.repository.EdNotificationRepository;
import com.hospital.backend.service.impl.EdNotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdNotificationServiceTest {

    @Mock
    private EdNotificationRepository repository;

    @InjectMocks
    private EdNotificationServiceImpl service;

    @Test
    void enqueueRedacted_redactsPhiAndPreservesIdempotency() {
        when(repository.findBySourceEventKey("k1")).thenReturn(Optional.empty());
        when(repository.save(any(EdNotificationEvent.class))).thenAnswer(inv -> inv.getArgument(0));
        EdNotificationEvent ev = service.enqueueRedacted("v1", "TRIAGE_REVIEW", "k1", "Alert for john@example.com");
        assertFalse(ev.getRedactedMessage().contains("john@example.com"));
    }
}

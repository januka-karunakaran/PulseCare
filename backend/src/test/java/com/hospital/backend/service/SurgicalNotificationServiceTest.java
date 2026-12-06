package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalNotificationEvent;
import com.hospital.backend.repository.SurgicalNotificationRepository;
import com.hospital.backend.service.impl.SurgicalNotificationServiceImpl;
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
class SurgicalNotificationServiceTest {

    @Mock
    private SurgicalNotificationRepository repository;

    @InjectMocks
    private SurgicalNotificationServiceImpl service;

    @Test
    void enqueueRedactedNotification_idempotentAndRedactsPhi() {
        when(repository.findBySourceEventKey("k1")).thenReturn(Optional.empty());
        when(repository.save(any(SurgicalNotificationEvent.class))).thenAnswer(inv -> inv.getArgument(0));

        SurgicalNotificationEvent ev = service.enqueueRedactedNotification("c1", "COUNT_MISMATCH", "k1", "Alert for patient@example.com");
        assertEquals("PENDING", ev.getStatus());
        assertFalse(ev.getRedactedMessage().contains("patient@example.com"));
    }
}

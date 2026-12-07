package com.hospital.backend.service;

import com.hospital.backend.model.IcuNotificationEvent;
import com.hospital.backend.repository.IcuNotificationRepository;
import com.hospital.backend.service.impl.IcuNotificationServiceImpl;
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
class IcuNotificationServiceTest {

    @Mock
    private IcuNotificationRepository repository;

    @InjectMocks
    private IcuNotificationServiceImpl service;

    @Test
    void enqueueRedacted_redactsPhi() {
        when(repository.findBySourceEventKey("k1")).thenReturn(Optional.empty());
        when(repository.save(any(IcuNotificationEvent.class))).thenAnswer(inv -> inv.getArgument(0));
        IcuNotificationEvent ev = service.enqueueRedacted("e1", "HANDOFF_PENDING", "k1", "Patient email: p@example.com");
        assertFalse(ev.getRedactedMessage().contains("p@example.com"));
    }
}

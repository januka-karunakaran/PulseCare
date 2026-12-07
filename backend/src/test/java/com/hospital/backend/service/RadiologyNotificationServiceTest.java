package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyNotificationEvent;
import com.hospital.backend.repository.RadiologyNotificationRepository;
import com.hospital.backend.service.impl.RadiologyNotificationServiceImpl;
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
class RadiologyNotificationServiceTest {

    @Mock
    private RadiologyNotificationRepository repository;

    @InjectMocks
    private RadiologyNotificationServiceImpl service;

    @Test
    void enqueueRedacted_redactsPhi() {
        when(repository.findBySourceEventKey("k1")).thenReturn(Optional.empty());
        when(repository.save(any(RadiologyNotificationEvent.class))).thenAnswer(inv -> inv.getArgument(0));
        RadiologyNotificationEvent ev = service.enqueueRedacted("o1", "REPORT_READY", "k1", "Report for patient@example.com");
        assertFalse(ev.getRedactedMessage().contains("patient@example.com"));
    }
}

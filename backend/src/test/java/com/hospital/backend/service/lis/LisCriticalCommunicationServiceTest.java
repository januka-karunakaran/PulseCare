package com.hospital.backend.service.lis;

import com.hospital.backend.enums.OutboxChannel;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.lis.LisCriticalAlertStatus;
import com.hospital.backend.model.NotificationOutbox;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.CriticalResultAlert;
import com.hospital.backend.repository.NotificationOutboxRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.repository.lis.CriticalResultAlertRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisCriticalCommunicationServiceTest {

    @Mock
    private CriticalResultAlertRepository alertRepository;
    @Mock
    private NotificationOutboxRepository outboxRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LisCriticalCommunicationService service;

    @Test
    void queueNotification_recordsQueuedAttemptWithoutMarkingDelivered() {
        CriticalResultAlert alert = CriticalResultAlert.builder()
                .id("alert-1").patientId("pat-1").testCode("K").measuredValue("6.9")
                .status(LisCriticalAlertStatus.OPEN).build();
        User doctor = User.builder().id("doc-1").email("doc@hospital.test").role(Role.DOCTOR).build();
        when(alertRepository.findById("alert-1")).thenReturn(Optional.of(alert));
        when(userRepository.findById("doc-1")).thenReturn(Optional.of(doctor));
        when(outboxRepository.save(any(NotificationOutbox.class))).thenAnswer(inv -> {
            NotificationOutbox o = inv.getArgument(0);
            o.setId("out-1");
            return o;
        });
        when(alertRepository.save(any(CriticalResultAlert.class))).thenAnswer(inv -> inv.getArgument(0));

        CriticalResultAlert updated = service.queueNotification("alert-1", "doc-1", OutboxChannel.IN_APP);
        assertEquals(LisCriticalAlertStatus.NOTIFYING, updated.getStatus());
        assertEquals(1, updated.getCommunicationAttempts().size());
        assertEquals("QUEUED", updated.getCommunicationAttempts().get(0).getDeliveryState());

        when(alertRepository.findById("alert-1")).thenReturn(Optional.of(updated));
        CriticalResultAlert failed = service.recordDeliveryOutcome("alert-1", "out-1", false, "Provider offline");
        assertEquals(LisCriticalAlertStatus.UNDELIVERED, failed.getStatus());
        assertEquals("FAILED", failed.getCommunicationAttempts().get(0).getDeliveryState());
    }
}

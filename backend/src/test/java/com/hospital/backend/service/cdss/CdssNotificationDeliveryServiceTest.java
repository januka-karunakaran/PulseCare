package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.OutboxStatus;
import com.hospital.backend.model.NotificationOutbox;
import com.hospital.backend.repository.NotificationOutboxRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CdssNotificationDeliveryServiceTest {

    @Test
    void transitionsToRetryThenFailedAfterMaxAttempts() {
        NotificationOutboxRepository repo = mock(NotificationOutboxRepository.class);
        CdssNotificationDeliveryService service = new CdssNotificationDeliveryService(repo);

        NotificationOutbox item = NotificationOutbox.builder()
                .id("out-1").attemptCount(1).maxAttempts(2).status(OutboxStatus.PENDING).build();
        when(repo.findById("out-1")).thenReturn(Optional.of(item));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        NotificationOutbox failed = service.recordDeliveryAttemptFailure("out-1", "PROVIDER_UNAVAILABLE", "SMTP not configured");
        assertEquals(OutboxStatus.FAILED, failed.getStatus());
        assertEquals(2, failed.getAttemptCount());
    }
}

package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.OutboxStatus;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.NotificationOutbox;
import com.hospital.backend.repository.NotificationOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CdssNotificationDeliveryService {

    private final NotificationOutboxRepository outboxRepository;

    public NotificationOutbox recordDeliveryAttemptFailure(String outboxId, String errorCode, String errorMessage) {
        NotificationOutbox item = outboxRepository.findById(outboxId)
                .orElseThrow(() -> new ResourceNotFoundException("Outbox notification not found: " + outboxId));
        int nextAttempt = item.getAttemptCount() + 1;
        item.setAttemptCount(nextAttempt);
        item.setLastErrorCode(errorCode);
        item.setLastErrorMessage(errorMessage);
        item.setUpdatedAt(Instant.now());

        if (nextAttempt >= item.getMaxAttempts()) {
            item.setStatus(OutboxStatus.FAILED);
        } else {
            item.setStatus(OutboxStatus.RETRY);
            long backoffSeconds = (long) Math.pow(2, nextAttempt) * 15L;
            item.setNextAttemptAt(Instant.now().plusSeconds(backoffSeconds));
        }
        return outboxRepository.save(item);
    }

    public NotificationOutbox markDelivered(String outboxId) {
        NotificationOutbox item = outboxRepository.findById(outboxId)
                .orElseThrow(() -> new ResourceNotFoundException("Outbox notification not found: " + outboxId));
        Instant now = Instant.now();
        item.setStatus(OutboxStatus.DELIVERED);
        item.setDeliveredAt(now);
        item.setUpdatedAt(now);
        return outboxRepository.save(item);
    }

    public List<NotificationOutbox> getAlertDeliveries(String alertId) {
        return outboxRepository.findByAggregateIdOrderByCreatedAtDesc(alertId);
    }
}

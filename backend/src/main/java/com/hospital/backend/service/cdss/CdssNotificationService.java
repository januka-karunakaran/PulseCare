package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.OutboxChannel;
import com.hospital.backend.enums.OutboxStatus;
import com.hospital.backend.model.NotificationOutbox;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.repository.NotificationOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CdssNotificationService {

    private final NotificationOutboxRepository outboxRepository;

    public NotificationOutbox enqueueAlertNotification(CdssAlert alert, String recipientUserId, String recipientRole) {
        String dedupKey = "CDSS_ALERT_" + alert.getId() + "_" + recipientUserId + "_IN_APP";
        return outboxRepository.findByDeduplicationKey(dedupKey).orElseGet(() -> {
            Instant now = Instant.now();
            NotificationOutbox outbox = NotificationOutbox.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("CDSS_DETERIORATION_ALERT")
                    .aggregateId(alert.getId())
                    .recipientUserId(recipientUserId)
                    .recipientRole(recipientRole)
                    .channel(OutboxChannel.IN_APP)
                    .payloadVersion(1)
                    .status(OutboxStatus.PENDING)
                    .attemptCount(0)
                    .maxAttempts(5)
                    .nextAttemptAt(now)
                    .createdAt(now)
                    .updatedAt(now)
                    .deduplicationKey(dedupKey)
                    .title("CDSS Clinical Alert: " + alert.getSeverity())
                    .message("NEWS2 score " + alert.getNews2Score() + " requires clinical review. External SMS/Email provider: NOT_CONFIGURED.")
                    .actionUrl("/cdss/alerts")
                    .metadata(Map.of(
                            "alertId", alert.getId(),
                            "severity", String.valueOf(alert.getSeverity()),
                            "externalSmsProvider", "NOT_CONFIGURED"
                    ))
                    .build();
            return outboxRepository.save(outbox);
        });
    }
}

package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.OutboxChannel;
import com.hospital.backend.enums.OutboxStatus;
import com.hospital.backend.model.NotificationOutbox;
import com.hospital.backend.model.medsafety.MedicationSafetyAlert;
import com.hospital.backend.repository.NotificationOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MedSafetyNotificationService {

    private final NotificationOutboxRepository outboxRepository;

    public NotificationOutbox notifyAlert(MedicationSafetyAlert alert, String recipientUserId, String recipientRole) {
        String dedupKey = "MED_SAFETY_ALERT_" + alert.getId() + "_" + recipientUserId;
        return outboxRepository.findByDeduplicationKey(dedupKey).orElseGet(() -> {
            Instant now = Instant.now();
            return outboxRepository.save(NotificationOutbox.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("MEDICATION_SAFETY_ALERT")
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
                    .title("Medication Safety Alert: " + alert.getAlertType())
                    .message(alert.getSummary() + " (External SMS/Email: NOT_CONFIGURED)")
                    .actionUrl("/medication-safety/review")
                    .metadata(Map.of(
                            "alertId", alert.getId(),
                            "severity", String.valueOf(alert.getSeverity()),
                            "externalNotificationProvider", "NOT_CONFIGURED"
                    ))
                    .build());
        });
    }
}

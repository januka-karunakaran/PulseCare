package com.hospital.backend.service.lis;

import com.hospital.backend.enums.OutboxChannel;
import com.hospital.backend.enums.OutboxStatus;
import com.hospital.backend.enums.lis.LisCriticalAlertStatus;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.NotificationOutbox;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.CriticalResultAlert;
import com.hospital.backend.repository.NotificationOutboxRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.repository.lis.CriticalResultAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LisCriticalCommunicationService {

    private final CriticalResultAlertRepository alertRepository;
    private final NotificationOutboxRepository outboxRepository;
    private final UserRepository userRepository;

    public CriticalResultAlert queueNotification(String alertId, String recipientUserId, OutboxChannel channel) {
        CriticalResultAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Critical result alert not found: " + alertId));
        User recipient = userRepository.findById(recipientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Recipient user not found: " + recipientUserId));
        Instant now = Instant.now();
        String eventId = "LIS-CRIT-" + UUID.randomUUID();
        NotificationOutbox outbox = outboxRepository.save(NotificationOutbox.builder()
                .eventId(eventId)
                .eventType("LIS_CRITICAL_RESULT")
                .aggregateId(alert.getId())
                .recipientUserId(recipient.getId())
                .recipientEmail(recipient.getEmail())
                .recipientRole(recipient.getRole() != null ? recipient.getRole().name() : "DOCTOR")
                .channel(channel != null ? channel : OutboxChannel.IN_APP)
                .payloadVersion(1)
                .status(OutboxStatus.PENDING)
                .attemptCount(0)
                .maxAttempts(3)
                .nextAttemptAt(now)
                .createdAt(now)
                .updatedAt(now)
                .deduplicationKey("lis-crit:" + alert.getId() + ":" + recipient.getId() + ":" + now.toEpochMilli())
                .title("Critical Lab Result: " + alert.getTestCode())
                .message("Critical value " + (alert.getMeasuredValue() != null ? alert.getMeasuredValue() : "") + " requires review")
                .actionUrl("/lab/critical-results")
                .metadata(Map.of(
                        "alertId", alert.getId(),
                        "testCode", alert.getTestCode(),
                        "measuredValue", alert.getMeasuredValue() != null ? alert.getMeasuredValue() : "",
                        "patientId", alert.getPatientId()))
                .build());

        alert.getCommunicationAttempts().add(CriticalResultAlert.CommunicationAttempt.builder()
                .recipientUserId(recipient.getId())
                .channel(outbox.getChannel().name())
                .outboxId(outbox.getId())
                .deliveryState("QUEUED")
                .notes("Queued to notification outbox; awaiting delivery confirmation")
                .attemptedAt(now)
                .build());
        if (alert.getStatus() == LisCriticalAlertStatus.OPEN || alert.getStatus() == LisCriticalAlertStatus.UNDELIVERED) {
            alert.setStatus(LisCriticalAlertStatus.NOTIFYING);
        }
        alert.setUpdatedAt(now);
        return alertRepository.save(alert);
    }

    public CriticalResultAlert recordDeliveryOutcome(String alertId, String outboxId, boolean delivered, String notes) {
        CriticalResultAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Critical result alert not found: " + alertId));
        Instant now = Instant.now();
        alert.getCommunicationAttempts().stream()
                .filter(a -> outboxId.equals(a.getOutboxId()))
                .forEach(a -> {
                    a.setDeliveryState(delivered ? "DELIVERED" : "FAILED");
                    a.setNotes(notes);
                });
        if (!delivered && alert.getStatus() == LisCriticalAlertStatus.NOTIFYING) {
            alert.setStatus(LisCriticalAlertStatus.UNDELIVERED);
        }
        alert.setUpdatedAt(now);
        return alertRepository.save(alert);
    }
}

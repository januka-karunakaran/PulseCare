package com.hospital.backend.service.impl;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.ClinicalTaskStatus;
import com.hospital.backend.enums.OutboxChannel;
import com.hospital.backend.enums.OutboxStatus;
import com.hospital.backend.model.ClinicalTask;
import com.hospital.backend.model.NotificationOutbox;
import com.hospital.backend.repository.ClinicalTaskRepository;
import com.hospital.backend.repository.NotificationOutboxRepository;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ClinicalEscalationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClinicalEscalationServiceImpl implements ClinicalEscalationService {

    private final ClinicalTaskRepository taskRepository;
    private final NotificationOutboxRepository outboxRepository;
    private final ClinicalAuditService auditService;

    @Override
    @Transactional
    public int escalateOverdueTasks() {
        Instant now = Instant.now();
        List<ClinicalTask> overdueTasks = taskRepository.findByStatusInAndDueAtBefore(
                Arrays.asList(ClinicalTaskStatus.PENDING, ClinicalTaskStatus.IN_PROGRESS), now);

        int escalatedCount = 0;
        for (ClinicalTask task : overdueTasks) {
            task.setStatus(ClinicalTaskStatus.ESCALATED);
            task.setUpdatedAt(now);
            taskRepository.save(task);

            String dedupKey = "ESCALATE_TASK_" + task.getId();
            if (outboxRepository.findByDeduplicationKey(dedupKey).isEmpty()) {
                Map<String, String> meta = new HashMap<>();
                meta.put("taskId", task.getId());
                meta.put("department", task.getDepartment());
                meta.put("priority", task.getPriority() != null ? task.getPriority().name() : "MEDIUM");

                // PHI-redacted notification payload (no patient name/MRN/diagnosis in outbox message)
                NotificationOutbox alert = NotificationOutbox.builder()
                        .eventId(UUID.randomUUID().toString())
                        .eventType("CLINICAL_TASK_ESCALATED")
                        .aggregateId(task.getId())
                        .recipientUserId(task.getAssignedToUserId() != null ? task.getAssignedToUserId() : "SUPERVISOR")
                        .recipientRole(task.getAssignedRole() != null ? task.getAssignedRole().name() : "NURSE")
                        .channel(OutboxChannel.IN_APP)
                        .payloadVersion(1)
                        .status(OutboxStatus.PENDING)
                        .attemptCount(0)
                        .maxAttempts(5)
                        .nextAttemptAt(now)
                        .createdAt(now)
                        .updatedAt(now)
                        .deduplicationKey(dedupKey)
                        .title("Overdue Clinical Task Escalated")
                        .message(String.format("Clinical task [%s] in %s is overdue and has been escalated.",
                                task.getId(), task.getDepartment()))
                        .actionUrl("/coordination/tasks")
                        .metadata(meta)
                        .build();

                outboxRepository.save(alert);
            }

            auditService.audit(task.getPatientId(), "CLINICAL_TASK", task.getId(),
                    ClinicalAuditAction.CLINICAL_TASK_ESCALATED, "SUCCESS", null,
                    "Overdue clinical task escalated");
            escalatedCount++;
        }

        return escalatedCount;
    }
}

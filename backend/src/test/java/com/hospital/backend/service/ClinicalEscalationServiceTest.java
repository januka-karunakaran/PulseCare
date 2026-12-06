package com.hospital.backend.service;

import com.hospital.backend.enums.ClinicalTaskPriority;
import com.hospital.backend.enums.ClinicalTaskStatus;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.ClinicalTask;
import com.hospital.backend.model.NotificationOutbox;
import com.hospital.backend.repository.ClinicalTaskRepository;
import com.hospital.backend.repository.NotificationOutboxRepository;
import com.hospital.backend.service.impl.ClinicalEscalationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinicalEscalationServiceTest {

    @Mock
    private ClinicalTaskRepository taskRepository;

    @Mock
    private NotificationOutboxRepository outboxRepository;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private ClinicalEscalationServiceImpl escalationService;

    @Test
    void testEscalateOverdueTasksWithPhiRedaction() {
        ClinicalTask overdue = ClinicalTask.builder()
                .id("task-overdue-1")
                .patientId("pat-secret-999")
                .title("Check John Doe's critical lab")
                .department("ICU")
                .assignedRole(StaffRole.NURSE)
                .priority(ClinicalTaskPriority.STAT)
                .status(ClinicalTaskStatus.PENDING)
                .dueAt(Instant.now().minusSeconds(600))
                .build();

        when(taskRepository.findByStatusInAndDueAtBefore(any(), any()))
                .thenReturn(Collections.singletonList(overdue));
        when(outboxRepository.findByDeduplicationKey("ESCALATE_TASK_task-overdue-1"))
                .thenReturn(Optional.empty());

        int count = escalationService.escalateOverdueTasks();
        assertThat(count).isEqualTo(1);
        assertThat(overdue.getStatus()).isEqualTo(ClinicalTaskStatus.ESCALATED);

        ArgumentCaptor<NotificationOutbox> outboxCaptor = ArgumentCaptor.forClass(NotificationOutbox.class);
        verify(outboxRepository).save(outboxCaptor.capture());
        NotificationOutbox savedAlert = outboxCaptor.getValue();
        assertThat(savedAlert.getMessage()).doesNotContain("John Doe");
        assertThat(savedAlert.getMessage()).doesNotContain("pat-secret-999");
        assertThat(savedAlert.getMessage()).contains("task-overdue-1");
    }
}

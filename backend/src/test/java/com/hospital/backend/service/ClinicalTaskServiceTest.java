package com.hospital.backend.service;

import com.hospital.backend.dto.coordination.CreateClinicalTaskRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.ClinicalTaskPriority;
import com.hospital.backend.enums.ClinicalTaskStatus;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.ClinicalTask;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.ClinicalTaskRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.service.impl.ClinicalTaskServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinicalTaskServiceTest {

    @Mock
    private ClinicalTaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private ClinicalTaskServiceImpl taskService;

    @Test
    void testCreateAndCompleteTask() {
        CreateClinicalTaskRequest req = CreateClinicalTaskRequest.builder()
                .patientId("pat-1")
                .admissionId("adm-1")
                .title("Administer IV Antibiotics")
                .department("ICU")
                .assignedRole(StaffRole.NURSE)
                .priority(ClinicalTaskPriority.HIGH)
                .dueAt(Instant.now().plusSeconds(3600))
                .build();

        when(taskRepository.save(any(ClinicalTask.class))).thenAnswer(i -> {
            ClinicalTask t = i.getArgument(0);
            if (t.getId() == null) t.setId("task-1");
            return t;
        });

        ClinicalTask created = taskService.createTask("doc-1", req);
        assertThat(created.getStatus()).isEqualTo(ClinicalTaskStatus.PENDING);
        assertThat(created.getPriority()).isEqualTo(ClinicalTaskPriority.HIGH);
        verify(auditService).audit(eq("pat-1"), eq("CLINICAL_TASK"), eq("task-1"),
                eq(ClinicalAuditAction.CLINICAL_TASK_CREATED), eq("SUCCESS"), eq(null), any());

        when(taskRepository.findById("task-1")).thenReturn(Optional.of(created));
        when(userRepository.findById("nurse-1")).thenReturn(Optional.of(
                User.builder().id("nurse-1").fullName("Nurse Alice").build()));

        ClinicalTask claimed = taskService.claimTask("task-1", "nurse-1");
        assertThat(claimed.getStatus()).isEqualTo(ClinicalTaskStatus.IN_PROGRESS);
        assertThat(claimed.getAssignedToName()).isEqualTo("Nurse Alice");

        ClinicalTask completed = taskService.completeTask("task-1", "nurse-1", "Administered 1g IV");
        assertThat(completed.getStatus()).isEqualTo(ClinicalTaskStatus.COMPLETED);
        assertThat(completed.getCompletionNotes()).isEqualTo("Administered 1g IV");
    }
}

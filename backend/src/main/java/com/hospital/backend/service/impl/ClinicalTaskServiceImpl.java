package com.hospital.backend.service.impl;

import com.hospital.backend.dto.coordination.CreateClinicalTaskRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.ClinicalTaskPriority;
import com.hospital.backend.enums.ClinicalTaskStatus;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.ClinicalTask;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.ClinicalTaskRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ClinicalTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClinicalTaskServiceImpl implements ClinicalTaskService {

    private final ClinicalTaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ClinicalAuditService auditService;

    @Override
    @Transactional
    public ClinicalTask createTask(String createdByUserId, CreateClinicalTaskRequest request) {
        String assigneeName = null;
        if (request.getAssignedToUserId() != null) {
            assigneeName = userRepository.findById(request.getAssignedToUserId())
                    .map(User::getFullName)
                    .orElse(null);
        }

        ClinicalTask task = ClinicalTask.builder()
                .patientId(request.getPatientId())
                .admissionId(request.getAdmissionId())
                .encounterId(request.getEncounterId())
                .title(request.getTitle())
                .description(request.getDescription())
                .department(request.getDepartment())
                .assignedRole(request.getAssignedRole())
                .assignedToUserId(request.getAssignedToUserId())
                .assignedToName(assigneeName)
                .priority(request.getPriority() != null ? request.getPriority() : ClinicalTaskPriority.MEDIUM)
                .status(ClinicalTaskStatus.PENDING)
                .dueAt(request.getDueAt())
                .createdByUserId(createdByUserId)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        ClinicalTask saved = taskRepository.save(task);
        auditService.audit(request.getPatientId(), "CLINICAL_TASK", saved.getId(),
                ClinicalAuditAction.CLINICAL_TASK_CREATED, "SUCCESS", null,
                "Clinical task created: " + saved.getTitle());
        return saved;
    }

    @Override
    @Transactional
    public ClinicalTask claimTask(String taskId, String userId) {
        ClinicalTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Clinical task not found: " + taskId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        task.setAssignedToUserId(userId);
        task.setAssignedToName(user.getFullName());
        if (task.getStatus() == ClinicalTaskStatus.PENDING) {
            task.setStatus(ClinicalTaskStatus.IN_PROGRESS);
        }
        task.setUpdatedAt(Instant.now());
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public ClinicalTask completeTask(String taskId, String userId, String notes) {
        ClinicalTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Clinical task not found: " + taskId));

        if (task.getStatus() == ClinicalTaskStatus.COMPLETED || task.getStatus() == ClinicalTaskStatus.CANCELLED) {
            throw new IllegalStateException("Task is already " + task.getStatus());
        }

        task.setStatus(ClinicalTaskStatus.COMPLETED);
        task.setCompletedByUserId(userId);
        task.setCompletedAt(Instant.now());
        task.setCompletionNotes(notes);
        task.setUpdatedAt(Instant.now());

        ClinicalTask saved = taskRepository.save(task);
        auditService.audit(saved.getPatientId(), "CLINICAL_TASK", saved.getId(),
                ClinicalAuditAction.CLINICAL_TASK_COMPLETED, "SUCCESS", null,
                "Clinical task completed: " + saved.getTitle());
        return saved;
    }

    @Override
    public Page<ClinicalTask> getRoleQueue(StaffRole role, ClinicalTaskStatus status, Pageable pageable) {
        return taskRepository.findByAssignedRoleAndStatus(
                role, status != null ? status : ClinicalTaskStatus.PENDING, pageable);
    }

    @Override
    public Page<ClinicalTask> getMyTasks(String userId, ClinicalTaskStatus status, Pageable pageable) {
        return taskRepository.findByAssignedToUserIdAndStatus(
                userId, status != null ? status : ClinicalTaskStatus.IN_PROGRESS, pageable);
    }

    @Override
    public List<ClinicalTask> getPatientTasks(String patientId) {
        return taskRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }
}

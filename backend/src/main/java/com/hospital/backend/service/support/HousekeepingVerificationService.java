package com.hospital.backend.service.support;

import com.hospital.backend.model.support.HousekeepingTask;
import com.hospital.backend.repository.support.HousekeepingTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HousekeepingVerificationService {

    private final HousekeepingTaskRepository repository;

    public HousekeepingTask verifyCompletion(String taskId, String supervisorId) {
        if (supervisorId == null || supervisorId.isBlank()) {
            throw new SecurityException("Supervisor verification required");
        }
        HousekeepingTask task = repository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        task.setStatus("SUPERVISOR_VERIFIED");
        task.setVerifiedBySupervisorId(supervisorId);
        return repository.save(task);
    }
}

package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuNursingTask;
import com.hospital.backend.repository.IcuNursingTaskRepository;
import com.hospital.backend.service.IcuNursingTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuNursingTaskServiceImpl implements IcuNursingTaskService {

    private final IcuNursingTaskRepository repository;

    @Override
    public IcuNursingTask createTask(String encounterId, String title, String assignedNurseId) {
        return repository.save(IcuNursingTask.builder()
                .encounterId(encounterId)
                .title(title)
                .assignedNurseId(assignedNurseId)
                .status("PENDING")
                .build());
    }

    @Override
    public IcuNursingTask completeTask(String taskId, String actorId) {
        IcuNursingTask task = repository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        task.setStatus("COMPLETED");
        task.setCompletedBy(actorId);
        task.setCompletedAt(Instant.now());
        return repository.save(task);
    }
}

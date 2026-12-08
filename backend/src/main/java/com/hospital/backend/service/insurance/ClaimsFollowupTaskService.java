package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimsFollowupTask;
import com.hospital.backend.repository.insurance.ClaimsFollowupTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimsFollowupTaskService {
    private final ClaimsFollowupTaskRepository taskRepository;

    public ClaimsFollowupTask createTask(ClaimsFollowupTask task) {
        task.setStatus("OPEN");
        return taskRepository.save(task);
    }
}

package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimsFollowupTask;
import com.hospital.backend.repository.insurance.ClaimsFollowupTaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaimsFollowupTaskServiceTest {
    @Mock
    private ClaimsFollowupTaskRepository taskRepository;

    @InjectMocks
    private ClaimsFollowupTaskService service;

    @Test
    void createsOpenFollowupTask() {
        ClaimsFollowupTask t = new ClaimsFollowupTask();
        t.setClaimNumber("CLM-1");
        when(taskRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("OPEN", service.createTask(t).getStatus());
    }
}

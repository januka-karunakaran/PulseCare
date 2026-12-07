package com.hospital.backend.service;

import com.hospital.backend.model.IcuNursingTask;
import com.hospital.backend.repository.IcuNursingTaskRepository;
import com.hospital.backend.service.impl.IcuNursingTaskServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuNursingTaskServiceTest {

    @Mock
    private IcuNursingTaskRepository repository;

    @InjectMocks
    private IcuNursingTaskServiceImpl service;

    @Test
    void completeTask_setsCompletedBy() {
        IcuNursingTask t = IcuNursingTask.builder().id("t1").status("PENDING").build();
        when(repository.findById("t1")).thenReturn(Optional.of(t));
        when(repository.save(any(IcuNursingTask.class))).thenAnswer(inv -> inv.getArgument(0));
        IcuNursingTask res = service.completeTask("t1", "nurse1");
        assertEquals("COMPLETED", res.getStatus());
        assertEquals("nurse1", res.getCompletedBy());
    }
}

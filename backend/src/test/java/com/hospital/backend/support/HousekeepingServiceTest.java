package com.hospital.backend.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.support.HousekeepingTask;
import com.hospital.backend.repository.support.HousekeepingTaskRepository;
import com.hospital.backend.service.support.HousekeepingService;
import org.junit.jupiter.api.Test;

class HousekeepingServiceTest {

    @Test
    void createsFacilityScopedHousekeepingTask() {
        HousekeepingTaskRepository repo = mock(HousekeepingTaskRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        HousekeepingService service = new HousekeepingService(repo);

        var saved = service.createTask(HousekeepingTask.builder().facilityId("fac-1").locationRef("WARD-A").build());
        assertEquals("ASSIGNED", saved.getStatus());
    }
}

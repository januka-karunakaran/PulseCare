package com.hospital.backend.service.support;

import com.hospital.backend.model.support.HousekeepingTask;
import com.hospital.backend.repository.support.HousekeepingTaskRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HousekeepingService {

    private final HousekeepingTaskRepository repository;

    public HousekeepingTask createTask(HousekeepingTask task) {
        return repository.save(task);
    }

    public List<HousekeepingTask> listByFacility(String facilityId) {
        return repository.findByFacilityId(facilityId);
    }
}

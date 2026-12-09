package com.hospital.backend.repository.support;

import com.hospital.backend.model.support.HousekeepingTask;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HousekeepingTaskRepository extends MongoRepository<HousekeepingTask, String> {
    List<HousekeepingTask> findByFacilityId(String facilityId);
}

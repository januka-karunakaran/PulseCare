package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.ClaimsFollowupTask;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ClaimsFollowupTaskRepository extends MongoRepository<ClaimsFollowupTask, String> {
    List<ClaimsFollowupTask> findByStatus(String status);
}

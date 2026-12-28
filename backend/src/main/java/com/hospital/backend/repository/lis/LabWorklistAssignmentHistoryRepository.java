package com.hospital.backend.repository.lis;

import com.hospital.backend.model.lis.LabWorklistAssignmentHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LabWorklistAssignmentHistoryRepository extends MongoRepository<LabWorklistAssignmentHistory, String> {
    List<LabWorklistAssignmentHistory> findByWorklistItemIdOrderByAssignedAtDesc(String worklistItemId);
}

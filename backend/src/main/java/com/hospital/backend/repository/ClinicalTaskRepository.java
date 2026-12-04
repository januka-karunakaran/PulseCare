package com.hospital.backend.repository;

import com.hospital.backend.enums.ClinicalTaskStatus;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.ClinicalTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ClinicalTaskRepository extends MongoRepository<ClinicalTask, String> {
    Page<ClinicalTask> findByAssignedRoleAndStatus(StaffRole role, ClinicalTaskStatus status, Pageable pageable);
    Page<ClinicalTask> findByAssignedToUserIdAndStatus(String userId, ClinicalTaskStatus status, Pageable pageable);
    List<ClinicalTask> findByPatientIdOrderByCreatedAtDesc(String patientId);
    List<ClinicalTask> findByStatusInAndDueAtBefore(List<ClinicalTaskStatus> statuses, Instant cutoff);
}

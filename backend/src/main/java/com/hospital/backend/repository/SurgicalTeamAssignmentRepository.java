package com.hospital.backend.repository;

import com.hospital.backend.model.SurgicalTeamAssignment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface SurgicalTeamAssignmentRepository extends MongoRepository<SurgicalTeamAssignment, String> {
    List<SurgicalTeamAssignment> findByCaseIdAndActiveTrue(String caseId);
    List<SurgicalTeamAssignment> findByStaffIdAndActiveTrueAndStartAtLessThanAndEndAtGreaterThan(
            String staffId, Instant endAt, Instant startAt);
}

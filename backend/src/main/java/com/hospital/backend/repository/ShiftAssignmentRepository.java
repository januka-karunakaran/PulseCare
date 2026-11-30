package com.hospital.backend.repository;

import com.hospital.backend.enums.ShiftAssignmentStatus;
import com.hospital.backend.model.ShiftAssignment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShiftAssignmentRepository extends MongoRepository<ShiftAssignment, String> {
    List<ShiftAssignment> findByRosterPeriodId(String rosterPeriodId);
    List<ShiftAssignment> findByUserIdAndDateBetween(String userId, LocalDate start, LocalDate end);
    List<ShiftAssignment> findByDepartmentAndDateBetween(String department, LocalDate start, LocalDate end);

    @Query("{ 'userId': ?0, 'status': 'SCHEDULED', 'startDateTime': { $lt: ?2 }, 'endDateTime': { $gt: ?1 } }")
    List<ShiftAssignment> findOverlappingShifts(String userId, Instant startDateTime, Instant endDateTime);

    @Query("{ 'userId': ?0, 'status': 'SCHEDULED', 'startDateTime': { $lt: ?2 }, 'endDateTime': { $gt: ?1 } }")
    List<ShiftAssignment> findShiftsWithinInterval(String userId, Instant windowStart, Instant windowEnd);
}

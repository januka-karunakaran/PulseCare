package com.hospital.backend.repository;

import com.hospital.backend.enums.LeaveStatus;
import com.hospital.backend.model.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRequestRepository extends MongoRepository<LeaveRequest, String> {
    Page<LeaveRequest> findByUserId(String userId, Pageable pageable);
    Page<LeaveRequest> findByDepartment(String department, Pageable pageable);
    Page<LeaveRequest> findByDepartmentAndStatus(String department, LeaveStatus status, Pageable pageable);

    @Query("{ 'userId': ?0, 'status': { $in: ['REQUESTED', 'APPROVED'] }, 'startDate': { $lte: ?2 }, 'endDate': { $gte: ?1 } }")
    List<LeaveRequest> findOverlappingLeave(String userId, LocalDate startDate, LocalDate endDate);
}

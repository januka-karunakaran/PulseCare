package com.hospital.backend.repository.hr;

import com.hospital.backend.model.hr.HrReportingAssignment;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HrReportingAssignmentRepository extends MongoRepository<HrReportingAssignment, String> {
    Optional<HrReportingAssignment> findByEmployeeId(String employeeId);
}

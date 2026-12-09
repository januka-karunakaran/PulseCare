package com.hospital.backend.repository.hr;

import com.hospital.backend.model.hr.EmployeeQualification;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EmployeeQualificationRepository extends MongoRepository<EmployeeQualification, String> {
    List<EmployeeQualification> findByEmployeeId(String employeeId);
}

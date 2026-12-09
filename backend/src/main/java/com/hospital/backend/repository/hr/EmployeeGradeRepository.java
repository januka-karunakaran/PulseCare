package com.hospital.backend.repository.hr;

import com.hospital.backend.model.hr.EmployeeGrade;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EmployeeGradeRepository extends MongoRepository<EmployeeGrade, String> {
}

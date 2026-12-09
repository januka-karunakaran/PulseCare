package com.hospital.backend.repository.hr;

import com.hospital.backend.model.hr.EmploymentContract;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EmploymentContractRepository extends MongoRepository<EmploymentContract, String> {
    List<EmploymentContract> findByEmployeeIdAndStatus(String employeeId, String status);
}

package com.hospital.backend.repository.hr;

import com.hospital.backend.model.hr.EmployeeMaster;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EmployeeMasterRepository extends MongoRepository<EmployeeMaster, String> {
    Optional<EmployeeMaster> findByEmployeeNumber(String employeeNumber);
    Optional<EmployeeMaster> findByUserIdAndFacilityId(String userId, String facilityId);
    List<EmployeeMaster> findByFacilityId(String facilityId);
}

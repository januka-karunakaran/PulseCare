package com.hospital.backend.repository.hr;

import com.hospital.backend.model.hr.HrSpecialDutyAllowance;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HrSpecialDutyAllowanceRepository extends MongoRepository<HrSpecialDutyAllowance, String> {
    Optional<HrSpecialDutyAllowance> findByEmployeeIdAndDutyDateAndDutyType(
            String employeeId, LocalDate dutyDate, String dutyType);
}

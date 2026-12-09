package com.hospital.backend.repository.hr;

import com.hospital.backend.model.hr.HrAttendanceRecord;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HrAttendanceRecordRepository extends MongoRepository<HrAttendanceRecord, String> {
    Optional<HrAttendanceRecord> findByEmployeeIdAndAttendanceDateColombo(String employeeId, LocalDate date);
}

package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.HrAttendanceRecord;
import com.hospital.backend.repository.hr.HrAttendanceRecordRepository;
import java.time.Instant;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HrAttendanceService {

    private static final ZoneId COLOMBO_ZONE = ZoneId.of("Asia/Colombo");
    private final HrAttendanceRecordRepository repository;

    public HrAttendanceRecord recordAttendance(String employeeId, String facilityId, Instant checkInUtc, Instant checkOutUtc) {
        if (checkOutUtc != null && checkOutUtc.isBefore(checkInUtc)) {
            throw new IllegalArgumentException("Check-out cannot be before check-in");
        }
        var businessDate = checkInUtc.atZone(COLOMBO_ZONE).toLocalDate();
        repository.findByEmployeeIdAndAttendanceDateColombo(employeeId, businessDate).ifPresent(r -> {
            throw new IllegalStateException("Duplicate attendance record for date " + businessDate);
        });
        HrAttendanceRecord record = HrAttendanceRecord.builder()
                .employeeId(employeeId)
                .facilityId(facilityId)
                .attendanceDateColombo(businessDate)
                .checkInUtc(checkInUtc)
                .checkOutUtc(checkOutUtc)
                .source("MANUAL")
                .build();
        return repository.save(record);
    }
}

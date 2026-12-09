package com.hospital.backend.model.hr;

import java.time.Instant;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "hr_attendance_records")
@CompoundIndex(name = "uniq_emp_date", def = "{'employeeId': 1, 'attendanceDateColombo': 1}", unique = true)
public class HrAttendanceRecord {
    @Id
    private String id;
    private String employeeId;
    private String facilityId;
    private LocalDate attendanceDateColombo;
    private Instant checkInUtc;
    private Instant checkOutUtc;
    private String source;
    @Builder.Default
    private String verificationStatus = "PENDING_VERIFICATION";
}

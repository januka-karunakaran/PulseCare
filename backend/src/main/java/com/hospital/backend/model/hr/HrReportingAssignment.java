package com.hospital.backend.model.hr;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "hr_reporting_assignments")
public class HrReportingAssignment {
    @Id
    private String id;
    @Indexed(unique = true)
    private String employeeId;
    private String managerEmployeeId;
    private String facilityId;
    private String department;
    private String costCentreCode;
    private LocalDate effectiveDate;
}

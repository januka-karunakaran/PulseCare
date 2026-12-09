package com.hospital.backend.model.hr;

import java.math.BigDecimal;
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
@Document(collection = "hr_employee_grades")
public class EmployeeGrade {
    @Id
    private String id;
    @Indexed(unique = true)
    private String gradeCode;
    private String band;
    private BigDecimal minSalaryLkr;
    private BigDecimal maxSalaryLkr;
    private LocalDate effectiveDate;
}

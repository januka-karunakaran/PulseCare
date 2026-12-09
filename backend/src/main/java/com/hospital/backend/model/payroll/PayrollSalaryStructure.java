package com.hospital.backend.model.payroll;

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
@Document(collection = "payroll_salary_structures")
public class PayrollSalaryStructure {
    @Id
    private String id;
    @Indexed
    private String employeeId;
    private BigDecimal basicSalary;
    private BigDecimal fixedAllowance;
    @Builder.Default
    private String currency = "LKR";
    private LocalDate effectiveDate;
}

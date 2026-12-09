package com.hospital.backend.model.payroll;

import java.math.BigDecimal;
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
@Document(collection = "payroll_payslips")
public class PayrollPayslip {
    @Id
    private String id;
    @Indexed
    private String employeeId;
    private String facilityId;
    private String periodCode;
    private BigDecimal grossSalaryLkr;
    private BigDecimal totalDeductionsLkr;
    private BigDecimal netSalaryLkr;
}

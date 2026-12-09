package com.hospital.backend.model.payroll;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "payroll_deduction_rules")
public class PayrollDeductionRule {
    @Id
    private String id;
    private String employeeId;
    private String deductionType;
    private BigDecimal amountLkr;
    @Builder.Default
    private boolean authorized = false;
}

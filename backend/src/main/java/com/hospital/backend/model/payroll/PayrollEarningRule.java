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
@Document(collection = "payroll_earning_rules")
public class PayrollEarningRule {
    @Id
    private String id;
    @Indexed(unique = true)
    private String ruleCode;
    private String category;
    private boolean taxable;
    private boolean contributionEligible;
    private String accountingCode;
    private BigDecimal defaultAmountLkr;
    private Integer version;
}

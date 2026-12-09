package com.hospital.backend.model.payroll;

import java.math.BigDecimal;
import java.time.LocalDate;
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
@Document(collection = "payroll_statutory_policies")
public class PayrollStatutoryPolicy {
    @Id
    private String id;
    private String facilityId;
    private BigDecimal epfEmployeeRate;
    private BigDecimal epfEmployerRate;
    private BigDecimal etfEmployerRate;
    private String apitTableRef;
    private String policySourceRef;
    private LocalDate effectiveFrom;
    @Builder.Default
    private String status = "NOT_CONFIGURED";
}

package com.hospital.backend.model.payroll;

import java.math.BigDecimal;
import java.time.Instant;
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
@Document(collection = "payroll_adjustments")
public class PayrollAdjustment {
    @Id
    private String id;
    @Indexed
    private String originalRunId;
    private String employeeId;
    private String adjustmentType;
    private BigDecimal deltaAmountLkr;
    private String reason;
    private Instant createdAt;
}

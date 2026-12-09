package com.hospital.backend.model.hr;

import java.math.BigDecimal;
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
@Document(collection = "hr_special_duty_allowances")
@CompoundIndex(name = "uniq_emp_date_type", def = "{'employeeId': 1, 'dutyDate': 1, 'dutyType': 1}", unique = true)
public class HrSpecialDutyAllowance {
    @Id
    private String id;
    private String employeeId;
    private LocalDate dutyDate;
    private String dutyType;
    private BigDecimal amountLkr;
}

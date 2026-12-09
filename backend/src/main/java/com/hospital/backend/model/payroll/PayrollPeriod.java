package com.hospital.backend.model.payroll;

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
@Document(collection = "payroll_periods")
@CompoundIndex(name = "uniq_period_facility", def = "{'periodCode': 1, 'facilityId': 1}", unique = true)
public class PayrollPeriod {
    @Id
    private String id;
    private String periodCode;
    private String facilityId;
    private LocalDate startDate;
    private LocalDate endDate;
    @Builder.Default
    private String status = "OPEN";
}

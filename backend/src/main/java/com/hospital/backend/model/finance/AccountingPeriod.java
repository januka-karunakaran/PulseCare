package com.hospital.backend.model.finance;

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
@Document(collection = "finance_accounting_periods")
@CompoundIndex(name = "uniq_acc_period_fac", def = "{'periodCode': 1, 'facilityId': 1}", unique = true)
public class AccountingPeriod {
    @Id
    private String id;
    private String periodCode;
    private String facilityId;
    private LocalDate startDate;
    private LocalDate endDate;
    @Builder.Default
    private String status = "OPEN";
}

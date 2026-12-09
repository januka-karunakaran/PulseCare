package com.hospital.backend.model.hr;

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
@Document(collection = "hr_timesheets")
public class HrTimesheet {
    @Id
    private String id;
    @Indexed
    private String employeeId;
    private String periodId;
    private BigDecimal regularHours;
    @Builder.Default
    private String status = "DRAFT";
    private String approvedByManagerId;
}

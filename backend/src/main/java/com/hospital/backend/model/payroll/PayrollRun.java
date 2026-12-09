package com.hospital.backend.model.payroll;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "payroll_runs")
public class PayrollRun {
    @Id
    private String id;
    private String periodId;
    private String facilityId;
    @Indexed(unique = true)
    private String idempotencyKey;
    private String preparedByStaffId;
    private String approvedByStaffId;
    @Builder.Default
    private String status = "DRAFT";
    @Version
    private Long version;
    private Instant createdAt;
}

package com.hospital.backend.model.hr;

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
@Document(collection = "hr_overtime_requests")
public class HrOvertimeRequest {
    @Id
    private String id;
    @Indexed
    private String employeeId;
    private Instant startUtc;
    private Instant endUtc;
    private BigDecimal hours;
    @Builder.Default
    private String status = "PENDING_APPROVAL";
}

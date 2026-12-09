package com.hospital.backend.model.quality;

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
@Document(collection = "quality_audit_executions")
public class QualityAuditExecution {
    @Id
    private String id;
    private String templateId;
    private String facilityId;
    private String findings;
    private String publishedByStaffId;
    @Builder.Default
    private String status = "IN_PROGRESS";
}

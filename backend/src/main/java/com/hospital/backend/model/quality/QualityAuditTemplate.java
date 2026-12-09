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
@Document(collection = "quality_audit_templates")
public class QualityAuditTemplate {
    @Id
    private String id;
    private String category;
    private Integer version;
    @Builder.Default
    private boolean lockedByCompletedAudits = false;
}

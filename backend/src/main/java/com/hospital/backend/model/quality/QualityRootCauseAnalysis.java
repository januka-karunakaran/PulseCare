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
@Document(collection = "quality_root_cause_analyses")
public class QualityRootCauseAnalysis {
    @Id
    private String id;
    private String incidentId;
    private String humanAuthoredFindings;
    private String approvedByStaffId;
    @Builder.Default
    private String status = "DRAFT";
}

package com.hospital.backend.model.quality;

import java.time.LocalDate;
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
@Document(collection = "quality_capa_actions")
public class QualityCapaAction {
    @Id
    private String id;
    private String facilityId;
    private String ownerStaffId;
    private LocalDate dueDate;
    private String completionEvidenceRef;
    private boolean effectivenessVerified;
    @Builder.Default
    private String status = "OPEN";
}

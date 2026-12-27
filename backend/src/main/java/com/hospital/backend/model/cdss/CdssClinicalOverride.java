package com.hospital.backend.model.cdss;

import com.hospital.backend.enums.cdss.CdssRiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "cdss_overrides")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CdssClinicalOverride {

    @Id
    private String id;

    @Indexed
    private String alertId;
    private String riskAssessmentId;
    private String patientId;

    private CdssRiskLevel originalRiskLevel;
    private CdssRiskLevel overriddenRiskLevel;
    private String reason;
    private String overriddenByUserId;
    private Instant overriddenAt;
}

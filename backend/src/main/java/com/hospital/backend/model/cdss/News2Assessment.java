package com.hospital.backend.model.cdss;

import com.hospital.backend.enums.cdss.ConsciousnessLevel;
import com.hospital.backend.enums.cdss.OxygenSaturationScale;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "cdss_news2_assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
    @CompoundIndex(name = "news2_patient_calc_idx", def = "{'patientId': 1, 'calculatedAt': -1}")
})
public class News2Assessment {

    @Id
    private String id;

    private String observationId;
    private String patientId;
    private String encounterId;
    private String department;

    private String ruleVersion;
    private String specificationReference;
    private boolean ruleClinicallyApproved;

    // Source observation values preserved for traceability
    private Integer respiratoryRate;
    private Integer oxygenSaturation;
    private OxygenSaturationScale oxygenSaturationScale;
    private Boolean supplementalOxygen;
    private Integer systolicBp;
    private Integer pulseRate;
    private Double temperatureCelsius;
    private ConsciousnessLevel consciousnessLevel;

    // Individual NEWS2 component scores
    private int respiratoryScore;
    private int spo2Score;
    private int supplementalOxygenScore;
    private int systolicBpScore;
    private int pulseScore;
    private int temperatureScore;
    private int consciousnessScore;

    private int totalScore;
    private boolean hasExtremeSingleParameter; // any single parameter == 3

    private String calculatedByUserId;
    private Instant calculatedAt;
    private String disclaimer;
}

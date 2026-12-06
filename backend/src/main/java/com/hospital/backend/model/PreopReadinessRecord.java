package com.hospital.backend.model;

import com.hospital.backend.enums.ConsentReferenceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "preop_readiness_records")
public class PreopReadinessRecord {
    @Id
    private String id;
    @Indexed(unique = true)
    private String caseId;
    private String patientId;
    private String intendedProcedure;
    private String siteOrLaterality;
    private boolean anesthesiaAssessmentCompleted;
    private String anesthesiaAssessedBy;
    private String consentDocumentRef;
    private ConsentReferenceStatus consentStatus;
    private String consentRecordedBy;
    private Instant consentRecordedAt;
    private Instant consentWithdrawnAt;
    private String emergencyOverrideReason;
    private String emergencyOverrideBy;

    @Version
    private Long version;
}

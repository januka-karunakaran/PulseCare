package com.hospital.backend.model.portal;

import java.time.Instant;
import java.util.Map;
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
@Document(collection = "portal_previsit_intakes")
public class PortalPrevisitIntake {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private String appointmentId;
    private String questionnaireVersion;
    private Map<String, String> responses;
    @Builder.Default
    private String provenance = "PATIENT_REPORTED_UNVERIFIED";
    @Builder.Default
    private String reviewStatus = "PENDING_STAFF_REVIEW";
    private Instant submittedAt;
}

package com.hospital.backend.model.portal;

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
@Document(collection = "telemedicine_informed_consents")
public class TelemedicineInformedConsent {
    @Id
    private String id;
    @Indexed
    private String appointmentId;
    private String patientId;
    private String actorId;
    private String consentVersion;
    private String consentMethod;
    @Builder.Default
    private boolean withdrawn = false;
    private Instant consentedAt;
    private Instant withdrawnAt;
}

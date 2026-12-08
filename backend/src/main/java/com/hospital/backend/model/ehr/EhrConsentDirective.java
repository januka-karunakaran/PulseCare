package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "ehr_consent_directives")
public class EhrConsentDirective {
    @Id
    private String id;

    @Indexed(unique = true)
    private String directiveId;

    @Indexed
    private String patientId;

    private String purpose = "SHARING";
    private String status = "ACTIVE";
    private Instant updatedAtUtc = Instant.now();
}

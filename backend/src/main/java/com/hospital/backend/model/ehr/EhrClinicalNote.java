package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "ehr_clinical_notes")
public class EhrClinicalNote {
    @Id
    private String id;

    @Indexed(unique = true)
    private String noteNumber;

    @Indexed
    private String patientId;

    private String encounterId;
    private String authorId;
    private String noteType = "SOAP";
    private String content;
    private String status = "DRAFT";
    private String signedBy;
    private Instant signedAtUtc;

    @Version
    private Long version;
}

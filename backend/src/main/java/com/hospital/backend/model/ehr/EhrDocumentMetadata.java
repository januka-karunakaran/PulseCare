package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "ehr_document_metadata")
public class EhrDocumentMetadata {
    @Id
    private String id;

    @Indexed(unique = true)
    private String documentId;

    @Indexed
    private String patientId;

    private String category;
    private String confidentialityLevel = "NORMAL";
    private String sha256Checksum;
    private String objectKey;
    private String status = "QUARANTINED";
    private boolean legalHold = false;
}

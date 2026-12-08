package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "ehr_allergies")
public class EhrAllergyRecord {
    @Id
    private String id;

    @Indexed
    private String patientId;

    private String substance;
    private String reaction;
    private String certaintyStatus = "UNKNOWN";
    private String recordedBy;
}

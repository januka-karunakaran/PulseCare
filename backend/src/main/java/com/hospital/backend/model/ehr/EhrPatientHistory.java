package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "ehr_patient_histories")
public class EhrPatientHistory {
    @Id
    private String id;

    @Indexed
    private String patientId;

    private String historyType;
    private String narrative;
    private String sensitivityLevel = "STANDARD";
    private String documentedBy;
}

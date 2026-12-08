package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "ehr_care_plans")
public class EhrCarePlan {
    @Id
    private String id;

    @Indexed
    private String patientId;

    private String goalSummary;
    private String ownerClinicianId;
    private String status = "ACTIVE";
}

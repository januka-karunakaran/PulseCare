package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "insurance_patient_policies")
public class PatientPolicyEnrollment {
    @Id
    private String id;

    @Indexed(unique = true)
    private String policyRef;

    @Indexed
    private String patientId;

    private String facilityId;
    private String payerCode;
    private String planCode;
    private String maskedPolicyNumber;
    private String status = "UNVERIFIED";
}

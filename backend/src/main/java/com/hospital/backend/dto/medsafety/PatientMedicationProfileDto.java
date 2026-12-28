package com.hospital.backend.dto.medsafety;

import com.hospital.backend.enums.medsafety.AllergyDocumentationState;
import com.hospital.backend.model.Prescription;
import com.hospital.backend.model.ehr.EhrAllergyRecord;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class PatientMedicationProfileDto {
    private String patientId;
    private AllergyDocumentationState allergyDocumentationState;
    private List<EhrAllergyRecord> allergyRecords;
    private List<Prescription> prescriptions;
    private Instant generatedAt;
}

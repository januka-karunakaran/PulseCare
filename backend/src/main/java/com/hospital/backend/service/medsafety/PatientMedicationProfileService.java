package com.hospital.backend.service.medsafety;

import com.hospital.backend.dto.medsafety.PatientMedicationProfileDto;
import com.hospital.backend.model.Prescription;
import com.hospital.backend.model.ehr.EhrAllergyRecord;
import com.hospital.backend.repository.PrescriptionRepository;
import com.hospital.backend.repository.ehr.EhrAllergyRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientMedicationProfileService {

    private final PrescriptionRepository prescriptionRepository;
    private final EhrAllergyRecordRepository allergyRepository;
    private final AllergyDocumentationEvaluator allergyEvaluator;

    public PatientMedicationProfileDto getProfile(String patientId) {
        List<Prescription> prescriptions = prescriptionRepository.findByPatientId(patientId);
        List<EhrAllergyRecord> allergies = allergyRepository.findByPatientId(patientId);
        return PatientMedicationProfileDto.builder()
                .patientId(patientId)
                .allergyDocumentationState(allergyEvaluator.classifyDocumentationState(allergies))
                .allergyRecords(allergies)
                .prescriptions(prescriptions)
                .generatedAt(Instant.now())
                .build();
    }
}

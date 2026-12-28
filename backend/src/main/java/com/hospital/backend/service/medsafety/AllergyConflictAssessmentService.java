package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.AllergyDocumentationState;
import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.model.ehr.EhrAllergyRecord;
import com.hospital.backend.model.medsafety.AllergyConflictAssessment;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import com.hospital.backend.repository.ehr.EhrAllergyRecordRepository;
import com.hospital.backend.repository.medsafety.AllergyConflictAssessmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AllergyConflictAssessmentService {

    private final EhrAllergyRecordRepository allergyRepository;
    private final AllergyDocumentationEvaluator documentationEvaluator;
    private final MedicationKnowledgeProvider knowledgeProvider;
    private final AllergyConflictAssessmentRepository assessmentRepository;

    public AllergyConflictAssessment assess(String patientId, List<MedicationIdentity> medications) {
        List<EhrAllergyRecord> records = allergyRepository.findByPatientId(patientId);
        AllergyDocumentationState docState = documentationEvaluator.classifyDocumentationState(records);
        MedKnowledgeProviderStatus providerStatus = knowledgeProvider.getStatus();

        List<String> allergens = records.stream()
                .filter(r -> !r.isNoKnownAllergiesConfirmed() && r.getSubstance() != null)
                .map(EhrAllergyRecord::getSubstance)
                .toList();

        List<MedicationKnowledgeProvider.ProviderAllergyConflict> conflicts =
                providerStatus == MedKnowledgeProviderStatus.CONFIGURED
                        ? knowledgeProvider.checkAllergyConflicts(medications, allergens)
                        : List.of();

        boolean incomplete = providerStatus != MedKnowledgeProviderStatus.CONFIGURED
                || docState == AllergyDocumentationState.ALLERGY_INFO_NOT_AVAILABLE
                || docState == AllergyDocumentationState.ALLERGY_REQUIRES_VERIFICATION;

        return assessmentRepository.save(AllergyConflictAssessment.builder()
                .patientId(patientId)
                .documentationState(docState)
                .providerStatus(providerStatus)
                .knowledgeSource(knowledgeProvider.getProviderName())
                .knowledgeVersion(knowledgeProvider.getKnowledgeVersion())
                .conflicts(conflicts)
                .incompleteAssessment(incomplete)
                .assessedAt(Instant.now())
                .build());
    }
}

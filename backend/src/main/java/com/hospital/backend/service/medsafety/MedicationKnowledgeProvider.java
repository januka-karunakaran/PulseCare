package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.model.medsafety.MedicationIdentity;

import java.util.List;

public interface MedicationKnowledgeProvider {

    MedKnowledgeProviderStatus getStatus();

    String getProviderName();

    String getKnowledgeVersion();

    List<ProviderInteractionFinding> checkInteractions(List<MedicationIdentity> medications);

    List<ProviderAllergyConflict> checkAllergyConflicts(List<MedicationIdentity> medications, List<String> documentedAllergens);

    record ProviderInteractionFinding(
            String drugA,
            String drugB,
            String severity,
            String clinicalSignificance,
            String evidenceReference,
            String recommendedReview
    ) {}

    record ProviderAllergyConflict(
            String medicationName,
            String allergenSubstance,
            String severity,
            String evidenceReference
    ) {}
}

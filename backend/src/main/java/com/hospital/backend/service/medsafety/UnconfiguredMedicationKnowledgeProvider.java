package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UnconfiguredMedicationKnowledgeProvider implements MedicationKnowledgeProvider {

    @Override
    public MedKnowledgeProviderStatus getStatus() {
        return MedKnowledgeProviderStatus.NOT_CONFIGURED;
    }

    @Override
    public String getProviderName() {
        return "NONE_CONFIGURED";
    }

    @Override
    public String getKnowledgeVersion() {
        return "N/A";
    }

    @Override
    public List<ProviderInteractionFinding> checkInteractions(List<MedicationIdentity> medications) {
        return List.of();
    }

    @Override
    public List<ProviderAllergyConflict> checkAllergyConflicts(List<MedicationIdentity> medications, List<String> documentedAllergens) {
        return List.of();
    }
}

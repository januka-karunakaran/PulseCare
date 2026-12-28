package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.model.medsafety.PatientDoseContext;
import com.hospital.backend.model.medsafety.StructuredDoseOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContextAwareDoseAssessmentService {

    private final DoseFrequencyValidator validator;
    private final MedicationKnowledgeProvider knowledgeProvider;

    public DoseAssessmentOutcome assess(StructuredDoseOrder order, PatientDoseContext context) {
        validator.validate(order);
        List<String> missingFactors = new ArrayList<>();
        if (context == null || context.getAgeYears() == null) missingFactors.add("ageYears");
        if (context == null || context.getWeightKg() == null) missingFactors.add("weightKg");
        if (context == null || context.getEgfrMlMin() == null) missingFactors.add("egfrMlMin (renal function)");
        if (context == null || context.getHepaticImpairment() == null) missingFactors.add("hepaticImpairment");

        boolean incomplete = knowledgeProvider.getStatus() != MedKnowledgeProviderStatus.CONFIGURED
                || !missingFactors.isEmpty();

        return new DoseAssessmentOutcome(
                true,
                incomplete,
                knowledgeProvider.getStatus(),
                missingFactors,
                "Dose structure valid; context-adjusted clinical dosing requires verified knowledge provider and complete patient parameters."
        );
    }

    public record DoseAssessmentOutcome(
            boolean structureValid,
            boolean incompleteAssessment,
            MedKnowledgeProviderStatus providerStatus,
            List<String> missingContextFactors,
            String advisoryNote
    ) {}
}

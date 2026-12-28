package com.hospital.backend.service.medsafety;

import com.hospital.backend.dto.medsafety.InteractionEvidenceView;
import com.hospital.backend.dto.medsafety.MedicationSafetyAggregateResult;
import com.hospital.backend.model.medsafety.AllergyConflictAssessment;
import com.hospital.backend.model.medsafety.DrugInteractionAssessment;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicationSafetyAssessmentService {

    private final AllergyConflictAssessmentService allergyService;
    private final DrugInteractionAssessmentService interactionService;
    private final DuplicateMedicationDetector duplicateDetector;
    private final HighRiskMedicationReviewService highRiskService;

    public MedicationSafetyAggregateResult runAssessment(String patientId, List<MedicationIdentity> medications) {
        AllergyConflictAssessment allergy = allergyService.assess(patientId, medications);
        DrugInteractionAssessment interaction = interactionService.evaluate(patientId, medications);
        var duplicates = duplicateDetector.detect(medications);
        var highRisk = highRiskService.evaluate(medications);

        return MedicationSafetyAggregateResult.assemble(
                patientId,
                allergy,
                InteractionEvidenceView.from(interaction),
                duplicates,
                highRisk
        );
    }
}

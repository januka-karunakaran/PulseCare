package com.hospital.backend.dto.medsafety;

import com.hospital.backend.model.medsafety.AllergyConflictAssessment;
import com.hospital.backend.model.medsafety.MedSafetyConstants;
import com.hospital.backend.service.medsafety.DuplicateMedicationDetector;
import com.hospital.backend.service.medsafety.HighRiskMedicationReviewService;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class MedicationSafetyAggregateResult {
    private String patientId;
    private AllergyConflictAssessment allergyAssessment;
    private InteractionEvidenceView interactionAssessment;
    private List<DuplicateMedicationDetector.DuplicateCandidate> duplicateFindings;
    private List<HighRiskMedicationReviewService.HighRiskMatch> highRiskMatches;
    private boolean incompleteAssessment;
    private Instant assessedAt;
    private String disclaimer;

    public static MedicationSafetyAggregateResult assemble(
            String patientId,
            AllergyConflictAssessment allergy,
            InteractionEvidenceView interactions,
            List<DuplicateMedicationDetector.DuplicateCandidate> duplicates,
            List<HighRiskMedicationReviewService.HighRiskMatch> highRisk) {
        boolean incomplete = allergy.isIncompleteAssessment() || interactions.isIncompleteAssessment();
        return MedicationSafetyAggregateResult.builder()
                .patientId(patientId)
                .allergyAssessment(allergy)
                .interactionAssessment(interactions)
                .duplicateFindings(duplicates)
                .highRiskMatches(highRisk)
                .incompleteAssessment(incomplete)
                .assessedAt(Instant.now())
                .disclaimer(MedSafetyConstants.SAFETY_DISCLAIMER)
                .build();
    }
}

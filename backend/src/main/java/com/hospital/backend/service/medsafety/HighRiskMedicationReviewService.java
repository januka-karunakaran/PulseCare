package com.hospital.backend.service.medsafety;

import com.hospital.backend.model.medsafety.HighRiskMedicationRule;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import com.hospital.backend.repository.medsafety.HighRiskMedicationRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HighRiskMedicationReviewService {

    private final HighRiskMedicationRuleRepository ruleRepository;
    private final MedicationIdentityNormalizer normalizer;

    public List<HighRiskMatch> evaluate(List<MedicationIdentity> medications) {
        if (medications == null || medications.isEmpty()) {
            return List.of();
        }
        List<HighRiskMatch> matches = new ArrayList<>();
        for (MedicationIdentity med : medications) {
            String normalized = normalizer.normalizeGenericName(med.getGenericName());
            if (normalized.isBlank()) continue;
            List<HighRiskMedicationRule> rules = ruleRepository
                    .findByGenericNameNormalizedAndActiveTrueAndClinicallyApprovedTrue(normalized);
            for (HighRiskMedicationRule r : rules) {
                matches.add(new HighRiskMatch(
                        med.getGenericName(),
                        r.getRiskCategory(),
                        r.getRuleVersion(),
                        r.getSourceReference()
                ));
            }
        }
        return matches;
    }

    public record HighRiskMatch(
            String genericName,
            String riskCategory,
            String ruleVersion,
            String sourceReference
    ) {}
}

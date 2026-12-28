package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.enums.medsafety.MedSafetySeverity;
import com.hospital.backend.model.medsafety.DrugInteractionAssessment;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import com.hospital.backend.repository.medsafety.DrugInteractionAssessmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DrugInteractionAssessmentService {

    private final ResilientKnowledgeProviderGateway gateway;
    private final DrugInteractionAssessmentRepository repository;

    public DrugInteractionAssessment evaluate(String patientId, List<MedicationIdentity> medications) {
        var result = gateway.queryInteractions(medications);
        Map<String, DrugInteractionAssessment.InteractionFinding> deduped = new LinkedHashMap<>();

        for (var f : result.findings()) {
            String a = f.drugA() != null ? f.drugA().trim().toUpperCase(Locale.ROOT) : "";
            String b = f.drugB() != null ? f.drugB().trim().toUpperCase(Locale.ROOT) : "";
            String pairKey = a.compareTo(b) <= 0 ? a + "|" + b : b + "|" + a;
            deduped.putIfAbsent(pairKey, DrugInteractionAssessment.InteractionFinding.builder()
                    .pairKey(pairKey)
                    .drugA(f.drugA())
                    .drugB(f.drugB())
                    .severity(parseSeverity(f.severity()))
                    .clinicalSignificance(f.clinicalSignificance())
                    .evidenceReference(f.evidenceReference())
                    .recommendedReview(f.recommendedReview())
                    .build());
        }

        boolean incomplete = result.status() != MedKnowledgeProviderStatus.CONFIGURED;
        return repository.save(DrugInteractionAssessment.builder()
                .patientId(patientId)
                .providerStatus(result.status())
                .knowledgeSource(result.providerName())
                .knowledgeVersion(result.knowledgeVersion())
                .incompleteAssessment(incomplete)
                .limitationNote(result.limitationNote())
                .findings(new ArrayList<>(deduped.values()))
                .assessedAt(Instant.now())
                .build());
    }

    private MedSafetySeverity parseSeverity(String raw) {
        if (raw == null) return MedSafetySeverity.UNKNOWN;
        try {
            return MedSafetySeverity.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return MedSafetySeverity.UNKNOWN;
        }
    }
}

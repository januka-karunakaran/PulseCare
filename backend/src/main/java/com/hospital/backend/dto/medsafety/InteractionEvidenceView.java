package com.hospital.backend.dto.medsafety;

import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.enums.medsafety.MedSafetySeverity;
import com.hospital.backend.model.medsafety.DrugInteractionAssessment;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class InteractionEvidenceView {
    private String assessmentId;
    private String patientId;
    private MedKnowledgeProviderStatus providerStatus;
    private String knowledgeSource;
    private String knowledgeVersion;
    private boolean incompleteAssessment;
    private String limitationNote;
    private Instant assessedAt;
    private List<FindingSummary> findings;

    @Data
    @Builder
    public static class FindingSummary {
        private String pairKey;
        private String drugA;
        private String drugB;
        private MedSafetySeverity severity;
        private String clinicalSignificance;
        private String evidenceReference;
        private String recommendedReview;
    }

    public static InteractionEvidenceView from(DrugInteractionAssessment a) {
        List<FindingSummary> mapped = a.getFindings() == null ? List.of() : a.getFindings().stream()
                .map(f -> FindingSummary.builder()
                        .pairKey(f.getPairKey())
                        .drugA(f.getDrugA())
                        .drugB(f.getDrugB())
                        .severity(f.getSeverity() != null ? f.getSeverity() : MedSafetySeverity.UNKNOWN)
                        .clinicalSignificance(f.getClinicalSignificance() != null ? f.getClinicalSignificance() : "NOT_PROVIDED_BY_KNOWLEDGE_SOURCE")
                        .evidenceReference(f.getEvidenceReference() != null ? f.getEvidenceReference() : "NONE")
                        .recommendedReview(f.getRecommendedReview() != null ? f.getRecommendedReview() : "Qualified clinician/pharmacist review required")
                        .build())
                .toList();

        return InteractionEvidenceView.builder()
                .assessmentId(a.getId())
                .patientId(a.getPatientId())
                .providerStatus(a.getProviderStatus())
                .knowledgeSource(a.getKnowledgeSource())
                .knowledgeVersion(a.getKnowledgeVersion())
                .incompleteAssessment(a.isIncompleteAssessment())
                .limitationNote(a.getLimitationNote())
                .assessedAt(a.getAssessedAt())
                .findings(mapped)
                .build();
    }
}

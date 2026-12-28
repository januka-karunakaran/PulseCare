package com.hospital.backend.model.medsafety;

import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.enums.medsafety.MedSafetySeverity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "med_safety_interaction_assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DrugInteractionAssessment {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private MedKnowledgeProviderStatus providerStatus;
    private String knowledgeSource;
    private String knowledgeVersion;
    private boolean incompleteAssessment;
    private String limitationNote;
    private List<InteractionFinding> findings;
    private Instant assessedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InteractionFinding {
        private String pairKey;
        private String drugA;
        private String drugB;
        private MedSafetySeverity severity;
        private String clinicalSignificance;
        private String evidenceReference;
        private String recommendedReview;
    }
}

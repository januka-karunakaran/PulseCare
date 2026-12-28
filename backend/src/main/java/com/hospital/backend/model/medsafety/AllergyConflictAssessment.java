package com.hospital.backend.model.medsafety;

import com.hospital.backend.enums.medsafety.AllergyDocumentationState;
import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.service.medsafety.MedicationKnowledgeProvider;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "med_safety_allergy_assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllergyConflictAssessment {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private AllergyDocumentationState documentationState;
    private MedKnowledgeProviderStatus providerStatus;
    private String knowledgeSource;
    private String knowledgeVersion;
    private List<MedicationKnowledgeProvider.ProviderAllergyConflict> conflicts;
    private boolean incompleteAssessment;
    private Instant assessedAt;
}

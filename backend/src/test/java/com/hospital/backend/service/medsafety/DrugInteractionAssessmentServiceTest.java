package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.model.medsafety.DrugInteractionAssessment;
import com.hospital.backend.repository.medsafety.DrugInteractionAssessmentRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DrugInteractionAssessmentServiceTest {

    @Test
    void deduplicatesSymmetricInteractionPairs() {
        MedicationKnowledgeProvider provider = mock(MedicationKnowledgeProvider.class);
        when(provider.getStatus()).thenReturn(MedKnowledgeProviderStatus.CONFIGURED);
        when(provider.getProviderName()).thenReturn("TEST_KB");
        when(provider.getKnowledgeVersion()).thenReturn("1.0");
        when(provider.checkInteractions(any())).thenReturn(List.of(
                new MedicationKnowledgeProvider.ProviderInteractionFinding("Warfarin", "Aspirin", "MAJOR", "Bleeding risk", "REF-1", "Monitor INR"),
                new MedicationKnowledgeProvider.ProviderInteractionFinding("Aspirin", "Warfarin", "MAJOR", "Bleeding risk", "REF-1", "Monitor INR")
        ));

        DrugInteractionAssessmentRepository repo = mock(DrugInteractionAssessmentRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        DrugInteractionAssessmentService service = new DrugInteractionAssessmentService(
                new ResilientKnowledgeProviderGateway(provider), repo);

        DrugInteractionAssessment assessment = service.evaluate("pat-1", List.of());
        assertEquals(1, assessment.getFindings().size());
        assertFalse(assessment.isIncompleteAssessment());
    }
}

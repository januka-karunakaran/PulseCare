package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.model.cdss.ClinicalRiskAssessment;
import com.hospital.backend.repository.cdss.CdssAlertRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CdssAlertGenerationServiceTest {

    @Test
    void doesNotGenerateAlertForLowRiskAndDeduplicatesExistingTrigger() {
        CdssAlertRepository repo = mock(CdssAlertRepository.class);
        CdssAlertGenerationService service = new CdssAlertGenerationService(repo);

        ClinicalRiskAssessment low = ClinicalRiskAssessment.builder()
                .id("risk-1").riskLevel(CdssRiskLevel.LOW).totalScore(2).build();
        assertTrue(service.generateForAssessment(low).isEmpty());
        verify(repo, never()).save(any());

        ClinicalRiskAssessment high = ClinicalRiskAssessment.builder()
                .id("risk-2").patientId("pat-1").riskLevel(CdssRiskLevel.HIGH).totalScore(8).build();
        CdssAlert existing = CdssAlert.builder().id("alert-1").triggerEventKey("NEWS2_RISK_risk-2").build();
        when(repo.findByTriggerEventKey("NEWS2_RISK_risk-2")).thenReturn(Optional.of(existing));

        Optional<CdssAlert> deduped = service.generateForAssessment(high);
        assertTrue(deduped.isPresent());
        assertEquals("alert-1", deduped.get().getId());
        verify(repo, never()).save(any());
    }
}

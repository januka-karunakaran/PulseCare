package com.hospital.backend.service.lis;

import com.hospital.backend.enums.LabResultInterpretation;
import com.hospital.backend.enums.lis.LisCriticalAlertStatus;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.lis.CriticalResultAlert;
import com.hospital.backend.model.lis.CriticalResultRule;
import com.hospital.backend.model.lis.LisDomainConstants;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.lis.CriticalResultAlertRepository;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisCriticalIdentificationServiceTest {

    @Mock
    private LabResultRepository resultRepository;
    @Mock
    private LisCriticalRuleService ruleService;
    @Mock
    private CriticalResultAlertRepository alertRepository;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisCriticalIdentificationService service;

    @Test
    void evaluateResult_triggersAlertOnApprovedCriticalRule() {
        LabResult result = LabResult.builder()
                .id("res-1").labOrderId("ord-1").patientId("pat-1")
                .testCode("K").numericValue(6.9).resultValue("6.9").unit("mmol/L").build();
        CriticalResultRule rule = CriticalResultRule.builder()
                .id("cr-1").testCode("K").ruleVersion(2).criticalLow(2.5).criticalHigh(6.5).build();
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(result));
        when(ruleService.getActiveRule("K")).thenReturn(Optional.of(rule));
        when(alertRepository.findByLabResultId("res-1")).thenReturn(Optional.empty());
        when(alertRepository.save(any(CriticalResultAlert.class))).thenAnswer(inv -> {
            CriticalResultAlert a = inv.getArgument(0);
            a.setId("alert-1");
            return a;
        });

        Optional<CriticalResultAlert> alertOpt = service.evaluateResult("res-1");
        assertTrue(alertOpt.isPresent());
        assertEquals(LisCriticalAlertStatus.OPEN, alertOpt.get().getStatus());
        assertEquals(2, alertOpt.get().getRuleVersion());
        assertEquals(LabResultInterpretation.CRITICAL, result.getInterpretation());
    }

    @Test
    void checkRuleAvailability_returnsExplicitUnavailableState() {
        when(ruleService.getActiveRule("XYZ")).thenReturn(Optional.empty());
        assertEquals(LisDomainConstants.UNAVAILABLE_CRITICAL_RULE, service.checkRuleAvailability("XYZ"));
    }
}

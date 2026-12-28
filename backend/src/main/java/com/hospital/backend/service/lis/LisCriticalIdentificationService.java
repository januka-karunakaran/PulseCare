package com.hospital.backend.service.lis;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LabResultInterpretation;
import com.hospital.backend.enums.lis.LisCriticalAlertStatus;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.lis.CriticalResultAlert;
import com.hospital.backend.model.lis.CriticalResultRule;
import com.hospital.backend.model.lis.LisDomainConstants;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.lis.CriticalResultAlertRepository;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LisCriticalIdentificationService {

    private final LabResultRepository resultRepository;
    private final LisCriticalRuleService ruleService;
    private final CriticalResultAlertRepository alertRepository;
    private final ClinicalAuditService auditService;

    public Optional<CriticalResultAlert> evaluateResult(String resultId) {
        LabResult result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab result not found: " + resultId));
        Optional<CriticalResultRule> activeRuleOpt = ruleService.getActiveRule(result.getTestCode());
        if (activeRuleOpt.isEmpty()) {
            return Optional.empty();
        }
        CriticalResultRule rule = activeRuleOpt.get();
        String flag = null;
        if (result.getNumericValue() != null) {
            double val = result.getNumericValue();
            if (rule.getCriticalLow() != null && val <= rule.getCriticalLow()) {
                flag = "CRITICAL_LOW";
            } else if (rule.getCriticalHigh() != null && val >= rule.getCriticalHigh()) {
                flag = "CRITICAL_HIGH";
            }
        } else if (rule.getCriticalTextMatch() != null && result.getTextValue() != null
                && result.getTextValue().toUpperCase().contains(rule.getCriticalTextMatch().trim().toUpperCase())) {
            flag = "CRITICAL";
        }
        if (flag == null) {
            return Optional.empty();
        }
        Instant now = Instant.now();
        result.setAbnormalFlag(flag);
        result.setInterpretation(LabResultInterpretation.CRITICAL);
        result.setUpdatedAt(now);
        resultRepository.save(result);

        CriticalResultAlert alert = alertRepository.findByLabResultId(result.getId())
                .orElseGet(() -> alertRepository.save(CriticalResultAlert.builder()
                        .labResultId(result.getId())
                        .labOrderId(result.getLabOrderId())
                        .patientId(result.getPatientId())
                        .testCode(result.getTestCode())
                        .ruleId(rule.getId())
                        .ruleVersion(rule.getRuleVersion())
                        .ruleEvaluationState("EVALUATED_CRITICAL")
                        .measuredValue(result.getResultValue())
                        .unit(result.getUnit())
                        .status(LisCriticalAlertStatus.OPEN)
                        .createdAt(now)
                        .updatedAt(now)
                        .build()));
        auditService.audit(result.getPatientId(), "CriticalResultAlert", alert.getId(),
                ClinicalAuditAction.LIS_CRITICAL_ALERT_TRIGGERED, "SUCCESS", null,
                "Critical " + result.getTestCode() + " (" + flag + ") via rule v" + rule.getRuleVersion());
        return Optional.of(alert);
    }

    public List<CriticalResultAlert> getOpenAlerts() {
        return alertRepository.findByStatusInOrderByCreatedAtDesc(List.of(
                LisCriticalAlertStatus.OPEN,
                LisCriticalAlertStatus.NOTIFYING,
                LisCriticalAlertStatus.ESCALATED,
                LisCriticalAlertStatus.UNDELIVERED));
    }

    public String checkRuleAvailability(String testCode) {
        return ruleService.getActiveRule(testCode)
                .map(r -> "APPROVED_RULE_V" + r.getRuleVersion())
                .orElse(LisDomainConstants.UNAVAILABLE_CRITICAL_RULE);
    }
}

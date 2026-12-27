package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssRuleStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.cdss.News2RuleDefinition;
import com.hospital.backend.repository.cdss.News2RuleDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CdssRuleApprovalService {

    private final News2RuleDefinitionRepository ruleRepository;

    public News2RuleDefinition approve(String ruleId, String approverUserId, String approvalNotes) {
        News2RuleDefinition rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found: " + ruleId));
        if (rule.getStatus() != CdssRuleStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT rules can be approved");
        }
        if (approverUserId != null && approverUserId.equals(rule.getCreatedByUserId())) {
            throw new BadRequestException("Maker-checker violation: rule creator cannot self-approve");
        }
        rule.setStatus(CdssRuleStatus.APPROVED);
        rule.setClinicallyApproved(true);
        rule.setApprovedByUserId(approverUserId);
        rule.setApprovedAt(Instant.now());
        rule.setApprovalNotes(approvalNotes);
        return ruleRepository.save(rule);
    }

    public News2RuleDefinition activate(String ruleId) {
        News2RuleDefinition rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found: " + ruleId));
        if (rule.getStatus() != CdssRuleStatus.APPROVED || !rule.isClinicallyApproved()) {
            throw new BadRequestException("Rule must be APPROVED before activation");
        }
        ruleRepository.findFirstByStatusOrderByApprovedAtDesc(CdssRuleStatus.ACTIVE)
                .ifPresent(prev -> {
                    prev.setStatus(CdssRuleStatus.RETIRED);
                    ruleRepository.save(prev);
                });
        rule.setStatus(CdssRuleStatus.ACTIVE);
        return ruleRepository.save(rule);
    }
}

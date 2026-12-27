package com.hospital.backend.service.cdss;

import com.hospital.backend.enums.cdss.CdssRuleStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.cdss.CdssClinicalSafetyConstants;
import com.hospital.backend.model.cdss.News2RuleDefinition;
import com.hospital.backend.repository.cdss.News2RuleDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CdssRuleGovernanceService {

    private final News2RuleDefinitionRepository ruleRepository;

    public News2RuleDefinition createDraft(News2RuleDefinition draft, String actorUserId) {
        if (draft.getRuleVersion() == null || draft.getRuleVersion().isBlank()) {
            throw new BadRequestException("ruleVersion is required");
        }
        if (ruleRepository.findByRuleVersion(draft.getRuleVersion()).isPresent()) {
            throw new BadRequestException("Rule version already exists: " + draft.getRuleVersion());
        }
        draft.setStatus(CdssRuleStatus.DRAFT);
        draft.setClinicallyApproved(false);
        if (draft.getSpecificationReference() == null || draft.getSpecificationReference().isBlank()) {
            draft.setSpecificationReference(CdssClinicalSafetyConstants.DEFAULT_NEWS2_SPEC_REFERENCE);
        }
        draft.setCreatedByUserId(actorUserId);
        draft.setCreatedAt(Instant.now());
        draft.setApprovedByUserId(null);
        draft.setApprovedAt(null);
        return ruleRepository.save(draft);
    }

    public News2RuleDefinition updateDraft(String ruleId, News2RuleDefinition updates) {
        News2RuleDefinition existing = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found: " + ruleId));
        if (existing.getStatus() != CdssRuleStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT rules may be edited; create a new version instead");
        }
        if (updates.getLowMediumThreshold() > 0) existing.setLowMediumThreshold(updates.getLowMediumThreshold());
        if (updates.getMediumThreshold() > 0) existing.setMediumThreshold(updates.getMediumThreshold());
        if (updates.getHighThreshold() > 0) existing.setHighThreshold(updates.getHighThreshold());
        if (updates.getSpecificationReference() != null) {
            existing.setSpecificationReference(updates.getSpecificationReference());
        }
        return ruleRepository.save(existing);
    }

    public List<News2RuleDefinition> listAllRules() {
        return ruleRepository.findAll();
    }
}

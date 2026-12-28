package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.CreateCriticalRuleRequest;
import com.hospital.backend.enums.lis.LisRuleGovernanceStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.CriticalResultRule;
import com.hospital.backend.repository.lis.CriticalResultRuleRepository;
import com.hospital.backend.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LisCriticalRuleService {

    private final CriticalResultRuleRepository ruleRepository;
    private final AuthorizationService authz;

    public CriticalResultRule createDraftRule(CreateCriticalRuleRequest request) {
        if (request.getCriticalLow() == null && request.getCriticalHigh() == null
                && (request.getCriticalTextMatch() == null || request.getCriticalTextMatch().isBlank())) {
            throw new BadRequestException("At least one critical threshold or text match must be specified");
        }
        if (request.getCriticalLow() != null && request.getCriticalHigh() != null
                && request.getCriticalLow() >= request.getCriticalHigh()) {
            throw new BadRequestException("criticalLow must be less than criticalHigh");
        }
        String code = request.getTestCode().trim().toUpperCase();
        int nextVersion = ruleRepository.findByTestCodeOrderByRuleVersionDesc(code).stream()
                .mapToInt(r -> r.getRuleVersion() != null ? r.getRuleVersion() : 0)
                .max()
                .orElse(0) + 1;
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        return ruleRepository.save(CriticalResultRule.builder()
                .testCode(code)
                .ruleVersion(nextVersion)
                .governanceStatus(LisRuleGovernanceStatus.DRAFT)
                .unit(request.getUnit().trim())
                .criticalLow(request.getCriticalLow())
                .criticalHigh(request.getCriticalHigh())
                .criticalTextMatch(request.getCriticalTextMatch())
                .governanceReference(request.getGovernanceReference())
                .createdByUserId(actor.getId())
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    public CriticalResultRule approveRule(String id) {
        CriticalResultRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Critical result rule not found: " + id));
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        rule.setGovernanceStatus(LisRuleGovernanceStatus.ACTIVE);
        rule.setApprovedByUserId(actor.getId());
        rule.setApprovedAt(now);
        rule.setUpdatedAt(now);
        return ruleRepository.save(rule);
    }

    public CriticalResultRule retireRule(String id) {
        CriticalResultRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Critical result rule not found: " + id));
        rule.setGovernanceStatus(LisRuleGovernanceStatus.RETIRED);
        rule.setUpdatedAt(Instant.now());
        return ruleRepository.save(rule);
    }

    public Optional<CriticalResultRule> getActiveRule(String testCode) {
        if (testCode == null || testCode.isBlank()) {
            return Optional.empty();
        }
        return ruleRepository.findFirstByTestCodeAndGovernanceStatusOrderByRuleVersionDesc(
                testCode.trim().toUpperCase(), LisRuleGovernanceStatus.ACTIVE);
    }

    public List<CriticalResultRule> getRulesForTest(String testCode) {
        return ruleRepository.findByTestCodeOrderByRuleVersionDesc(testCode.trim().toUpperCase());
    }
}

package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.CreateCriticalRuleRequest;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.lis.LisRuleGovernanceStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.CriticalResultRule;
import com.hospital.backend.repository.lis.CriticalResultRuleRepository;
import com.hospital.backend.security.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisCriticalRuleServiceTest {

    @Mock
    private CriticalResultRuleRepository ruleRepository;
    @Mock
    private AuthorizationService authz;

    @InjectMocks
    private LisCriticalRuleService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
    }

    @Test
    void createDraftRule_requiresThresholdOrMatch() {
        assertThrows(BadRequestException.class, () -> service.createDraftRule(
                CreateCriticalRuleRequest.builder().testCode("K").unit("mmol/L").build()));
    }

    @Test
    void createAndApproveRule_incrementsVersionAndActivates() {
        when(ruleRepository.findByTestCodeOrderByRuleVersionDesc("K")).thenReturn(List.of());
        when(ruleRepository.save(any(CriticalResultRule.class))).thenAnswer(inv -> {
            CriticalResultRule r = inv.getArgument(0);
            if (r.getId() == null) r.setId("cr-1");
            return r;
        });

        CriticalResultRule draft = service.createDraftRule(CreateCriticalRuleRequest.builder()
                .testCode("K").unit("mmol/L").criticalLow(2.5).criticalHigh(6.5).governanceReference("LAB-GOV-2026").build());
        assertEquals(LisRuleGovernanceStatus.DRAFT, draft.getGovernanceStatus());
        assertEquals(1, draft.getRuleVersion());

        when(ruleRepository.findById("cr-1")).thenReturn(Optional.of(draft));
        CriticalResultRule approved = service.approveRule("cr-1");
        assertEquals(LisRuleGovernanceStatus.ACTIVE, approved.getGovernanceStatus());
        assertNotNull(approved.getApprovedAt());
    }
}

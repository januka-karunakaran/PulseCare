package com.hospital.backend.controller.cdss;

import com.hospital.backend.enums.cdss.CdssAlertStatus;
import com.hospital.backend.enums.cdss.CdssRiskLevel;
import com.hospital.backend.enums.cdss.ConsciousnessLevel;
import com.hospital.backend.enums.cdss.OxygenSaturationScale;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.ClinicalObservation;
import com.hospital.backend.model.cdss.CdssAlert;
import com.hospital.backend.model.cdss.News2RuleDefinition;
import com.hospital.backend.repository.ClinicalObservationRepository;
import com.hospital.backend.repository.cdss.CdssAlertRepository;
import com.hospital.backend.repository.cdss.News2RuleDefinitionRepository;
import com.hospital.backend.service.cdss.CdssOverrideService;
import com.hospital.backend.service.cdss.CdssRuleApprovalService;
import com.hospital.backend.service.cdss.CdssRuleGovernanceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CdssIntegrationSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClinicalObservationRepository observationRepository;

    @Autowired
    private CdssRuleGovernanceService ruleGovernanceService;

    @Autowired
    private CdssRuleApprovalService ruleApprovalService;

    @Autowired
    private CdssOverrideService overrideService;

    @Autowired
    private CdssAlertRepository alertRepository;

    @Autowired
    private News2RuleDefinitionRepository ruleRepository;

    @Test
    @WithMockUser(roles = "PATIENT")
    void patientCannotAccessCdssDashboardOrRules() throws Exception {
        mockMvc.perform(get("/api/cdss/dashboard/assessments"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/cdss/rules"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/cdss/audit/patient/pat-1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void doctorCannotApproveClinicalRules() throws Exception {
        mockMvc.perform(post("/api/cdss/rules/rule-1/approve"))
                .andExpect(status().isForbidden());
    }

    @Test
    void makerCheckerPreventsSelfApprovalAndOverrideRequiresReason() {
        String version = "NEWS2-TEST-" + UUID.randomUUID();
        News2RuleDefinition draft = ruleGovernanceService.createDraft(
                News2RuleDefinition.builder().ruleVersion(version).mediumThreshold(5).highThreshold(7).build(),
                "admin-creator");
        assertThrows(BadRequestException.class, () ->
                ruleApprovalService.approve(draft.getId(), "admin-creator", "Self approval"));

        News2RuleDefinition approved = ruleApprovalService.approve(draft.getId(), "admin-approver", "Verified");
        assertTrue(approved.isClinicallyApproved());

        CdssAlert alert = alertRepository.save(CdssAlert.builder()
                .triggerEventKey("TEST_" + UUID.randomUUID())
                .patientId("pat-test")
                .severity(CdssRiskLevel.HIGH)
                .status(CdssAlertStatus.OPEN)
                .news2Score(8)
                .build());
        assertThrows(BadRequestException.class, () ->
                overrideService.overrideAlert(alert.getId(), CdssRiskLevel.LOW, "short", "doc-1"));
        assertDoesNotThrow(() ->
                overrideService.overrideAlert(alert.getId(), CdssRiskLevel.LOW, "Clinical assessment confirms stable baseline", "doc-1"));

        ClinicalObservation obs = observationRepository.save(ClinicalObservation.builder()
                .patientId("pat-test").respiratoryRate(18).oxygenSaturation(97)
                .oxygenSaturationScale(OxygenSaturationScale.SCALE_1).supplementalOxygen(false)
                .systolicBp(120).heartRate(75).temperature(36.8)
                .consciousnessLevel(ConsciousnessLevel.ALERT).build());
        assertNotNull(obs.getId());
    }
}

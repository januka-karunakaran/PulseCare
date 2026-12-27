package com.hospital.backend.controller.cdss;

import com.hospital.backend.model.cdss.News2RuleDefinition;
import com.hospital.backend.service.cdss.CdssRuleApprovalService;
import com.hospital.backend.service.cdss.CdssRuleGovernanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cdss/rules")
@RequiredArgsConstructor
public class CdssRuleGovernanceController {

    private final CdssRuleGovernanceService governanceService;
    private final CdssRuleApprovalService approvalService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<News2RuleDefinition>> listRules() {
        return ResponseEntity.ok(governanceService.listAllRules());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<News2RuleDefinition> createDraft(
            @RequestBody News2RuleDefinition draft,
            Authentication auth) {
        return ResponseEntity.ok(governanceService.createDraft(draft, auth.getName()));
    }

    @PutMapping("/{ruleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<News2RuleDefinition> updateDraft(
            @PathVariable String ruleId,
            @RequestBody News2RuleDefinition updates) {
        return ResponseEntity.ok(governanceService.updateDraft(ruleId, updates));
    }

    @PostMapping("/{ruleId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<News2RuleDefinition> approve(
            @PathVariable String ruleId,
            @RequestBody(required = false) Map<String, String> body,
            Authentication auth) {
        String notes = body != null ? body.get("approvalNotes") : null;
        return ResponseEntity.ok(approvalService.approve(ruleId, auth.getName(), notes));
    }

    @PostMapping("/{ruleId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<News2RuleDefinition> activate(@PathVariable String ruleId) {
        return ResponseEntity.ok(approvalService.activate(ruleId));
    }
}

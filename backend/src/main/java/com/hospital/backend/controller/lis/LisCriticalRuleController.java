package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.CreateCriticalRuleRequest;
import com.hospital.backend.model.lis.CriticalResultRule;
import com.hospital.backend.service.lis.LisCriticalRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lis/critical-rules")
@RequiredArgsConstructor
public class LisCriticalRuleController {

    private final LisCriticalRuleService ruleService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CriticalResultRule> createDraft(@Valid @RequestBody CreateCriticalRuleRequest request) {
        return new ResponseEntity<>(ruleService.createDraftRule(request), HttpStatus.CREATED);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<CriticalResultRule> approve(@PathVariable String id) {
        return ResponseEntity.ok(ruleService.approveRule(id));
    }

    @PostMapping("/{id}/retire")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CriticalResultRule> retire(@PathVariable String id) {
        return ResponseEntity.ok(ruleService.retireRule(id));
    }

    @GetMapping("/tests/{testCode}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<CriticalResultRule>> getForTest(@PathVariable String testCode) {
        return ResponseEntity.ok(ruleService.getRulesForTest(testCode));
    }
}

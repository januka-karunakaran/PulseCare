package com.hospital.backend.controller;

import com.hospital.backend.dto.common.ApiResponse;
import com.hospital.backend.service.ClinicalEscalationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coordination/escalations")
@RequiredArgsConstructor
public class ClinicalEscalationController {

    private final ClinicalEscalationService escalationService;

    @PostMapping("/run")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<Integer>> runEscalations() {
        int count = escalationService.escalateOverdueTasks();
        return ResponseEntity.ok(ApiResponse.success("Overdue clinical tasks escalated", count));
    }
}

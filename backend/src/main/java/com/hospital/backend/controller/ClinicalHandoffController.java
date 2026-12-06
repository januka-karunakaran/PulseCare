package com.hospital.backend.controller;

import com.hospital.backend.dto.common.ApiResponse;
import com.hospital.backend.model.ClinicalHandoff;
import com.hospital.backend.model.User;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalHandoffService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coordination/handoffs")
@RequiredArgsConstructor
public class ClinicalHandoffController {

    private final ClinicalHandoffService handoffService;
    private final AuthorizationService authz;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<ClinicalHandoff>> createHandoff(@RequestBody ClinicalHandoff handoff) {
        User user = authz.getCurrentUser();
        ClinicalHandoff created = handoffService.createHandoff(user.getId(), handoff);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Clinical handoff submitted", created));
    }

    @PutMapping("/{id}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<ClinicalHandoff>> acknowledgeHandoff(
            @PathVariable String id,
            @RequestBody(required = false) Map<String, String> body) {
        User user = authz.getCurrentUser();
        String notes = body != null ? body.get("notes") : null;
        ClinicalHandoff ack = handoffService.acknowledgeHandoff(id, user.getId(), notes);
        return ResponseEntity.ok(ApiResponse.success("Clinical handoff acknowledged", ack));
    }

    @GetMapping("/pending")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ClinicalHandoff>>> getPendingHandoffs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User user = authz.getCurrentUser();
        Page<ClinicalHandoff> handoffs = handoffService.getPendingHandoffsForUser(user.getId(), PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("Pending handoffs retrieved", handoffs));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasRole('ADMIN') or @authz.canAccessPatient(#patientId)")
    public ResponseEntity<ApiResponse<List<ClinicalHandoff>>> getPatientHandoffs(@PathVariable String patientId) {
        List<ClinicalHandoff> handoffs = handoffService.getPatientHandoffs(patientId);
        return ResponseEntity.ok(ApiResponse.success("Patient handoffs retrieved", handoffs));
    }
}
